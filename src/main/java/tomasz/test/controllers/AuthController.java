package tomasz.test.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import tomasz.test.loggers.DatabaseLogger;
import tomasz.test.models.user.User;
import tomasz.test.security.JwtUtil;
import tomasz.test.services.UserService;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

  private final AuthenticationManager authenticationManager;
  private final JwtUtil jwtUtil;
  private final UserService userService; // Add this to verify user exists before authentication

  @PostMapping("/login")
  public ResponseEntity<?> login(@RequestBody LoginRequest request, HttpServletResponse response) {
    try {
      // Pre-check if user exists in database to provide better error messages
      Optional<User> userOpt = userService.findByUsername(request.username());
      if (userOpt.isEmpty()) {
        log.error("Login attempt for non-existent user: {}", request.username());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(Map.of("error", "User does not exist. Please register."));
      }

      log.info("Attempting authentication for user: {}", request.username());
      Authentication authentication = authenticationManager.authenticate(
          new UsernamePasswordAuthenticationToken(request.username(), request.password()));

      SecurityContextHolder.getContext().setAuthentication(authentication);
      UserDetails userDetails = (UserDetails) authentication.getPrincipal();
      String token = jwtUtil.generateToken(userDetails);

      // Create cookie with encoded token
      Cookie jwtCookie = new Cookie("jwt_token", URLEncoder.encode(token, StandardCharsets.UTF_8));
      jwtCookie.setPath("/");
      jwtCookie.setHttpOnly(true);
      jwtCookie.setMaxAge(24 * 60 * 60); // 24 hours
      response.addCookie(jwtCookie);

      log.info("Successfully authenticated user: {}", request.username());
      return ResponseEntity.ok()
          .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
          .body(Map.of(
              "token", token,
              "username", userDetails.getUsername(),
              "roles", userDetails.getAuthorities()));
    } catch (BadCredentialsException e) {
      log.error("Authentication failed for user: {}", request.username());

      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(Map.of("error", "Invalid credentials"));
    }
  }
}

record LoginRequest(String username, String password) {
}

record AuthResponse(String token, String username, boolean success) {
}

record ErrorResponse(String message) {
}
