package com.fraudguard;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.*;

@RestController @RequestMapping("/api/investigations")
public class InvestigationController {
  private final InvestigationRepo repo; private final AlertRepo alerts; private final UserRepo users; private final AuditService audit;
  InvestigationController(InvestigationRepo r, AlertRepo a, UserRepo u, AuditService au) { repo = r; alerts = a; users = u; audit = au; }

  /** Adds analyst notes. An outcome moves the alert to that status; otherwise an OPEN alert becomes UNDER_REVIEW. */
  @PostMapping
  public Investigation create(@RequestBody Dtos.InvestigationReq q, Authentication a) {
    FraudAlert al = alerts.findById(q.alertId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Alert not found"));
    if (q.notes() == null || q.notes().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Notes are required");
    String outcome = q.outcome() == null || q.outcome().isBlank() ? null : q.outcome();
    if (outcome != null && !Set.of("CONFIRMED_FRAUD", "FALSE_POSITIVE").contains(outcome)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid outcome");
    Investigation i = new Investigation(); i.alert = al; i.analyst = users.findByEmail(a.getName()).orElseThrow(); i.notes = q.notes(); i.outcome = outcome;
    repo.save(i);
    if (outcome != null) al.status = outcome; else if (al.status.equals("OPEN")) al.status = "UNDER_REVIEW";
    al.updatedAt = LocalDateTime.now(); alerts.save(al);
    audit.log(a.getName(), "INVESTIGATION", "Alert " + al.id + (outcome == null ? " note added" : " outcome " + outcome));
    return i;
  }

  @GetMapping
  public List<Investigation> list(@RequestParam Long alertId) {
    return repo.findByAlertOrderByCreatedAtDesc(alerts.findById(alertId).orElseThrow());
  }
}
