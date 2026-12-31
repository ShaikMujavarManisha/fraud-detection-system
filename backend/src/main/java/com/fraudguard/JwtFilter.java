package com.fraudguard;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;

@Component
public class JwtFilter extends OncePerRequestFilter {
  private final JwtUtil jwt; private final UserRepo users;
  JwtFilter(JwtUtil jwt, UserRepo users) { this.jwt = jwt; this.users = users; }
  @Override protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws ServletException, IOException {
    String h = req.getHeader("Authorization");
    if (h != null && h.startsWith("Bearer ")) {
      try {
        users.findByEmail(jwt.subject(h.substring(7))).ifPresent(u ->
          SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
            u.email, null, List.of(new SimpleGrantedAuthority("ROLE_" + u.role)))));
      } catch (Exception ignored) { /* invalid token -> unauthenticated */ }
    }
    chain.doFilter(req, res);
  }
}
