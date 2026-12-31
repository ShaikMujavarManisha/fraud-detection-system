package com.fraudguard;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name = "investigation")
public class Investigation {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  @ManyToOne @JsonIgnore public FraudAlert alert;
  @ManyToOne public User analyst;
  @Column(length = 2000) public String notes;
  public String outcome; // optional: CONFIRMED_FRAUD | FALSE_POSITIVE
  public LocalDateTime createdAt = LocalDateTime.now();
}
