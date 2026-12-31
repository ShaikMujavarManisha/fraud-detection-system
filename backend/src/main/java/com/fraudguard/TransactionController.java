package com.fraudguard;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@RestController
public class TransactionController {
  private final TransactionRepo txns; private final AccountRepo accounts; private final UserRepo users; private final FraudService fraud;
  private final FeatureRepo features; private final AssessmentRepo assessments; private final AlertRepo alerts; private final AuditService audit;
  TransactionController(TransactionRepo t, AccountRepo a, UserRepo u, FraudService f, FeatureRepo fe, AssessmentRepo as, AlertRepo al, AuditService au) {
    txns = t; accounts = a; users = u; fraud = f; features = fe; assessments = as; alerts = al; audit = au;
  }
  private User me(Authentication a) { return users.findByEmail(a.getName()).orElseThrow(); }
  private boolean isStaff(Authentication a) { return a.getAuthorities().stream().noneMatch(x -> x.getAuthority().equals("ROLE_CUSTOMER")); }

  @GetMapping("/api/accounts/mine")
  public List<Account> myAccounts(Authentication a) { return accounts.findByUser(me(a)); }

  @PostMapping("/api/transactions")
  public Transaction create(@RequestBody Dtos.CreateTxn q, Authentication a) {
    User me = me(a);
    Account acc = accounts.findById(q.accountId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
    if (!acc.user.id.equals(me.id)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    if (q.amount() == null || q.amount().signum() <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Amount must be positive");
    Transaction t = new Transaction();
    t.account = acc; t.amount = q.amount(); t.category = q.category() == null ? "Other" : q.category();
    t.location = q.location() == null || q.location().isBlank() ? acc.homeCity : q.location().trim();
    boolean fail = Boolean.TRUE.equals(q.simulateFailure()) || acc.balance.compareTo(q.amount()) < 0; // simulateFailure is for testing the repeated-failure rule
    t.status = fail ? "FAILED" : "SUCCESS";
    if (!fail) { acc.balance = acc.balance.subtract(q.amount()); accounts.save(acc); }
    txns.save(t);
    fraud.analyze(t);
    audit.log(me.email, "CREATE_TRANSACTION", "Txn " + t.id + " amount " + t.amount + " " + t.status);
    return t;
  }

  @GetMapping("/api/transactions")
  public List<Transaction> list(@RequestParam(required = false) String status, @RequestParam(required = false) String category,
      @RequestParam(required = false) String fraudStatus, @RequestParam(required = false) BigDecimal minAmount, Authentication a) {
    List<Transaction> base = isStaff(a) ? txns.findAllByOrderByCreatedAtDesc() : txns.findByAccountUserOrderByCreatedAtDesc(me(a));
    return base.stream()
      .filter(t -> status == null || status.isBlank() || t.status.equals(status))
      .filter(t -> category == null || category.isBlank() || category.equals(t.category))
      .filter(t -> fraudStatus == null || fraudStatus.isBlank() || t.fraudStatus.equals(fraudStatus))
      .filter(t -> minAmount == null || t.amount.compareTo(minAmount) >= 0)
      .collect(Collectors.toList());
  }

  /** Staff see features and risk scores; customers never see scoring details. */
  @GetMapping("/api/transactions/{id}")
  public Dtos.TxnDetail get(@PathVariable Long id, Authentication a) {
    Transaction t = txns.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    if (!isStaff(a)) {
      if (!t.account.user.email.equals(a.getName())) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
      return new Dtos.TxnDetail(t, null, null);
    }
    return new Dtos.TxnDetail(t, features.findByTransaction(t).orElse(null), assessments.findByTransactionOrderByCreatedAtDesc(t));
  }

  @GetMapping("/api/transactions/alerts/mine")
  public List<Map<String, Object>> myAlerts(Authentication a) {
    return alerts.findByTransactionAccountUser(me(a)).stream().map(al -> {
      Map<String, Object> m = new LinkedHashMap<>();
      m.put("transactionId", al.transaction.id); m.put("amount", al.transaction.amount); m.put("date", al.createdAt);
      m.put("message", "This transaction is under review by our security team."); return m;
    }).collect(Collectors.toList());
  }
}
