package com.fraudguard;
import org.springframework.stereotype.Service;

@Service
public class AuditService {
  private final AuditRepo repo;
  AuditService(AuditRepo repo) { this.repo = repo; }
  public void log(String actor, String action, String details) {
    AuditLog l = new AuditLog(); l.actor = actor; l.action = action; l.details = details; repo.save(l);
  }
}
