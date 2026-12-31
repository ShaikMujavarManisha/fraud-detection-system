package com.fraudguard;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController @RequestMapping("/api/fraud")
public class FraudController {
  static final Set<String> STATUSES = Set.of("OPEN", "UNDER_REVIEW", "CONFIRMED_FRAUD", "FALSE_POSITIVE", "CLOSED");
  private final TransactionRepo txns; private final AlertRepo alerts; private final AssessmentRepo assessments;
  private final InvestigationRepo investigations; private final FraudService fraud; private final AuditService audit;
  FraudController(TransactionRepo t, AlertRepo al, AssessmentRepo as, InvestigationRepo i, FraudService f, AuditService au) {
    txns = t; alerts = al; assessments = as; investigations = i; fraud = f; audit = au;
  }
  private RiskAssessment latest(Transaction t) { return assessments.findByTransactionOrderByCreatedAtDesc(t).stream().findFirst().orElse(null); }

  @PostMapping("/analyze/{id}")
  public RiskAssessment analyze(@PathVariable Long id, Authentication a) {
    Transaction t = txns.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    RiskAssessment r = fraud.analyze(t);
    audit.log(a.getName(), "RE_ANALYZE", "Txn " + id + " score " + r.finalScore);
    return r;
  }

  @GetMapping("/alerts")
  public List<Dtos.AlertView> alerts(@RequestParam(required = false) String status) {
    List<FraudAlert> list = status == null || status.isBlank() ? alerts.findAllByOrderByCreatedAtDesc() : alerts.findByStatusOrderByCreatedAtDesc(status);
    return list.stream().map(al -> new Dtos.AlertView(al, latest(al.transaction), investigations.findByAlertOrderByCreatedAtDesc(al))).collect(Collectors.toList());
  }

  @GetMapping("/high-risk")
  public List<Map<String, Object>> highRisk() {
    return txns.findByFraudStatus("FLAGGED").stream().map(t -> Map.entry(t, latest(t)))
      .filter(e -> e.getValue() != null && e.getValue().finalScore >= 60)
      .sorted((x, y) -> y.getValue().finalScore - x.getValue().finalScore)
      .map(e -> { Map<String, Object> m = new LinkedHashMap<>(); m.put("transaction", e.getKey()); m.put("assessment", e.getValue()); return m; })
      .collect(Collectors.toList());
  }

  @PutMapping("/alerts/{id}/status")
  public FraudAlert status(@PathVariable Long id, @RequestBody Dtos.StatusReq q, Authentication a) {
    FraudAlert al = alerts.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    if (!STATUSES.contains(q.status())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status");
    if ("CLOSED".equals(q.status()) && !(al.status.equals("CONFIRMED_FRAUD") || al.status.equals("FALSE_POSITIVE")))
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Record an outcome (CONFIRMED_FRAUD or FALSE_POSITIVE) before closing");
    audit.log(a.getName(), "ALERT_STATUS", "Alert " + id + ": " + al.status + " -> " + q.status());
    al.status = q.status(); al.updatedAt = LocalDateTime.now();
    return alerts.save(al);
  }

  @GetMapping("/stats")
  public Map<String, Object> stats() {
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("totalTransactions", txns.count()); m.put("normal", txns.countByFraudStatus("NORMAL")); m.put("flagged", txns.countByFraudStatus("FLAGGED"));
    m.put("highRisk", highRisk().size());
    m.put("openAlerts", alerts.countByStatus("OPEN")); m.put("underReview", alerts.countByStatus("UNDER_REVIEW"));
    m.put("confirmedFraud", alerts.countByStatus("CONFIRMED_FRAUD")); m.put("falsePositives", alerts.countByStatus("FALSE_POSITIVE"));
    Map<String, Long> byCat = txns.findAll().stream().collect(Collectors.groupingBy(t -> t.category == null ? "Other" : t.category, TreeMap::new, Collectors.counting()));
    m.put("byCategory", byCat);
    return m;
  }
}
