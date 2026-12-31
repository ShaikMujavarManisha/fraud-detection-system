package com.fraudguard;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity @Table(name = "accounts")
public class Account {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  @ManyToOne public User user;
  @Column(unique = true) public String accountNumber;
  public BigDecimal balance = BigDecimal.ZERO;
  public String homeCity;
}
