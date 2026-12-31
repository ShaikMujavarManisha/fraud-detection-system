package com.fraudguard;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name = "fraud_alerts")
public class FraudAlert {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  @OneToOne public Transaction transaction;
  public String status = "OPEN"; // OPEN | UNDER_REVIEW | CONFIRMED_FRAUD | FALSE_POSITIVE | CLOSED
  public LocalDateTime createdAt = LocalDateTime.now();
  public LocalDateTime updatedAt = LocalDateTime.now();
}
