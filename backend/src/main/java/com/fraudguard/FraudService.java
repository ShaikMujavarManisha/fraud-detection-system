package com.fraudguard;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class FraudService {
  @Value("${fraud.amount-threshold:50000}") double amountThreshold;
  @Value("${fraud.flag-score:60}") int flagScore;
  private final TransactionRepo txns; private final FeatureRepo features; private final AssessmentRepo assessments;
  private final AlertRepo alerts; private final MlClient ml; private final AuditService audit;
  FraudService(TransactionRepo t, FeatureRepo f, AssessmentRepo a, AlertRepo al, MlClient m, AuditService au) {
    txns = t; features = f; assessments = a; alerts = al; ml = m; audit = au;
  }

  /**
   * Hybrid detection. Rule score (0-100) is the sum of transparent rules; ML score (0-100) comes from the Python model.
   * Final score = max(rule, ml). Final score >= flag-score => FLAGGED (for human review, never auto-declared fraud).
   */
  @Transactional
  public RiskAssessment analyze(Transaction t) {
    Account acc = t.account; LocalDateTime now = t.createdAt;
    List<Transaction> hist = txns.findByAccountAndCreatedAtBeforeOrderByCreatedAtDesc(acc, now).stream()
      .filter(x -> x.createdAt.isAfter(now.minusDays(30))).collect(Collectors.toList());
    List<Transaction> ok = hist.stream().filter(x -> "SUCCESS".equals(x.status)).collect(Collectors.toList());

    double avg = ok.stream().mapToDouble(x -> x.amount.doubleValue()).average().orElse(0);
    int count10 = (int) hist.stream().filter(x -> x.createdAt.isAfter(now.minusMinutes(10))).count() + 1;
    int failed30 = (int) hist.stream().filter(x -> "FAILED".equals(x.status) && x.createdAt.isAfter(now.minusMinutes(30))).count();
    Set<String> known = ok.stream().filter(x -> x.location != null).map(x -> x.location.toLowerCase().trim()).collect(Collectors.toSet());
    if (acc.homeCity != null) known.add(acc.homeCity.toLowerCase().trim());
    boolean locAnomaly = t.location != null && !t.location.isBlank() && !known.contains(t.location.toLowerCase().trim());
    double amount = t.amount.doubleValue();
    double ratio = avg > 0 ? amount / avg : 0;

    List<String> reasons = new ArrayList<>(); int rule = 0;
    if (amount > amountThreshold) { rule += 30; reasons.add("Amount above threshold of " + (long) amountThreshold + " (+30)"); }
    if (ok.size() >= 3 && ratio >= 5) { rule += 30; reasons.add(String.format("Amount is %.1fx this account's usual average (+30)", ratio)); }
    if (count10 > 5) { rule += 25; reasons.add(count10 + " transactions within 10 minutes (+25)"); }
    if (locAnomaly) { rule += 30; reasons.add("Unusual location: " + t.location + " (+30)"); }
    if (failed30 >= 3) { rule += 25; reasons.add(failed30 + " failed attempts in the last 30 minutes (+25)"); }
    rule = Math.min(rule, 100);

    TransactionFeature f = features.findByTransaction(t).orElseGet(TransactionFeature::new);
    f.transaction = t; f.amount = amount; f.avgAmount = avg; f.amountRatio = ratio; f.hourOfDay = now.getHour();
    f.txnCount10m = count10; f.failedAttempts30m = failed30; f.locationAnomaly = locAnomaly;
    features.save(f);

    Map<String, Object> payload = new LinkedHashMap<>();
    payload.put("amount", amount); payload.put("hour", f.hourOfDay); payload.put("txnCount10m", count10);
    payload.put("failedAttempts30m", failed30); payload.put("amountRatio", ratio);
    payload.put("locationAnomaly", locAnomaly ? 1 : 0); payload.put("avgAmount", avg);
    Optional<MlClient.Prediction> p = ml.predict(payload);

    int fin = Math.max(rule, p.map(MlClient.Prediction::score).orElse(0));
    p.ifPresent(x -> { reasons.add("ML model risk score: " + x.score()); if (x.anomaly()) reasons.add("ML: statistical anomaly vs normal behaviour"); });
    if (reasons.isEmpty()) reasons.add("No risk signals triggered");

    RiskAssessment ra = new RiskAssessment();
    ra.transaction = t; ra.ruleScore = rule; ra.mlScore = p.map(MlClient.Prediction::score).orElse(null); ra.finalScore = fin;
    ra.riskLevel = fin >= 80 ? "CRITICAL" : fin >= 60 ? "HIGH" : fin >= 30 ? "MEDIUM" : "LOW";
    ra.modelUsed = p.map(MlClient.Prediction::model).orElse("RULES_ONLY");
    ra.reasons = String.join("\n", reasons);
    assessments.save(ra);

    boolean flagged = fin >= flagScore;
    t.fraudStatus = flagged ? "FLAGGED" : "NORMAL"; txns.save(t);
    if (flagged && alerts.findByTransaction(t).isEmpty()) {
      FraudAlert al = new FraudAlert(); al.transaction = t; alerts.save(al);
      audit.log("SYSTEM", "TRANSACTION_FLAGGED", "Transaction " + t.id + " scored " + fin + " (" + ra.riskLevel + ")");
    }
    return ra;
  }
}
