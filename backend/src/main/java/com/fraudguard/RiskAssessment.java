package com.fraudguard;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name = "risk_assessments")
public class RiskAssessment {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  @ManyToOne @JsonIgnore public Transaction transaction;
  public int ruleScore;
  public Integer mlScore;
  public int finalScore;
  public String riskLevel; // LOW | MEDIUM | HIGH | CRITICAL
  public String modelUsed;
  @Column(length = 1000) public String reasons;
  public LocalDateTime createdAt = LocalDateTime.now();
}
