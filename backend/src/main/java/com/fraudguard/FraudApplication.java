package com.fraudguard;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class FraudApplication {
  public static void main(String[] a) { SpringApplication.run(FraudApplication.class, a); }

  @Bean CommandLineRunner seed(UserRepo users, PasswordEncoder enc) {
    return x -> {
      seedUser(users, enc, "Admin", "admin@fraud.com", "Admin@123", Role.ADMIN);
      seedUser(users, enc, "Fraud Analyst", "analyst@fraud.com", "Analyst@123", Role.ANALYST);
    };
  }
  private void seedUser(UserRepo users, PasswordEncoder enc, String name, String email, String pw, Role role) {
    if (users.findByEmail(email).isPresent()) return;
    User u = new User(); u.name = name; u.email = email; u.password = enc.encode(pw); u.role = role; users.save(u);
  }
}
