package com.fraudguard;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity @Table(name = "transaction_features")
public class TransactionFeature {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  @OneToOne @JsonIgnore public Transaction transaction;
  public double amount, avgAmount, amountRatio;
  public int hourOfDay, txnCount10m, failedAttempts30m;
  public boolean locationAnomaly;
}
