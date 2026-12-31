package com.fraudguard;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController @RequestMapping("/api/admin")
public class AdminController {
  private final UserRepo users; private final AuditRepo audits; private final PasswordEncoder enc; private final AuditService audit;
  AdminController(UserRepo u, AuditRepo a, PasswordEncoder e, AuditService au) { users = u; audits = a; enc = e; audit = au; }

  @GetMapping("/users") public List<User> users() { return users.findAll(); }
  @GetMapping("/audit-logs") public List<AuditLog> logs() { return audits.findTop100ByOrderByCreatedAtDesc(); }

  @PostMapping("/users")
  public User createStaff(@RequestBody Dtos.CreateUser q, Authentication a) {
    if (q.email() == null || q.password() == null || q.password().length() < 6 || q.name() == null)
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name, email and password (6+ chars) required");
    if (!"ANALYST".equals(q.role()) && !"ADMIN".equals(q.role())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role must be ANALYST or ADMIN");
    if (users.findByEmail(q.email().toLowerCase()).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
    User u = new User(); u.name = q.name(); u.email = q.email().toLowerCase(); u.password = enc.encode(q.password()); u.role = Role.valueOf(q.role());
    audit.log(a.getName(), "CREATE_STAFF", u.email + " as " + u.role);
    return users.save(u);
  }
}
