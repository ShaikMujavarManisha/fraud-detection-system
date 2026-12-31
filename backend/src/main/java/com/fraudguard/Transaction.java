package com.fraudguard;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "transactions")
public class Transaction {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  @ManyToOne public Account account;
  public BigDecimal amount;
  public String category, location;
  public LocalDateTime createdAt = LocalDateTime.now();
  public String status = "SUCCESS";      // SUCCESS | FAILED
  public String fraudStatus = "PENDING"; // PENDING | NORMAL | FLAGGED
}
