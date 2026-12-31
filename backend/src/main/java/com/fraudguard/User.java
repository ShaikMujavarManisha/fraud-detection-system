package com.fraudguard;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity @Table(name = "users")
public class User {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  public String name;
  @Column(unique = true, nullable = false) public String email;
  @JsonIgnore public String password;
  @Enumerated(EnumType.STRING) public Role role;
}
