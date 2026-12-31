package com.fraudguard;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;

@RestController @RequestMapping("/api/auth")
public class AuthController {
  private final UserRepo users; private final AccountRepo accounts; private final PasswordEncoder enc; private final JwtUtil jwt; private final AuditService audit;
  AuthController(UserRepo u, AccountRepo a, PasswordEncoder e, JwtUtil j, AuditService au) { users = u; accounts = a; enc = e; jwt = j; audit = au; }

  /** Public registration always creates a CUSTOMER with a new account. Staff are created by an admin. */
  @PostMapping("/register")
  public Dtos.AuthResponse register(@RequestBody Dtos.Register r) {
    if (r.name() == null || r.email() == null || r.password() == null || r.password().length() < 6)
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name, email and a password of 6+ characters are required");
    if (users.findByEmail(r.email().toLowerCase()).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
    User u = new User(); u.name = r.name(); u.email = r.email().toLowerCase(); u.password = enc.encode(r.password()); u.role = Role.CUSTOMER;
    users.save(u);
    Account a = new Account(); a.user = u; a.homeCity = r.homeCity() == null || r.homeCity().isBlank() ? "Hyderabad" : r.homeCity().trim();
    a.accountNumber = "ACC" + (1000000000L + ThreadLocalRandom.current().nextLong(9000000000L));
    a.balance = new BigDecimal("500000"); // demo starting balance (synthetic money)
    accounts.save(a);
    audit.log(u.email, "REGISTER", "Customer registered");
    return new Dtos.AuthResponse(jwt.create(u.email, u.role.name()), u.role.name(), u.name);
  }

  @PostMapping("/login")
  public Dtos.AuthResponse login(@RequestBody Dtos.Login l) {
    User u = users.findByEmail(l.email() == null ? "" : l.email().toLowerCase())
      .filter(x -> enc.matches(l.password(), x.password))
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
    audit.log(u.email, "LOGIN", "Role " + u.role);
    return new Dtos.AuthResponse(jwt.create(u.email, u.role.name()), u.role.name(), u.name);
  }
}
