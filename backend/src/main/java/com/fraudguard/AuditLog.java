package com.fraudguard;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name = "audit_logs")
public class AuditLog {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  public String actor, action;
  @Column(length = 500) public String details;
  public LocalDateTime createdAt = LocalDateTime.now();
}
