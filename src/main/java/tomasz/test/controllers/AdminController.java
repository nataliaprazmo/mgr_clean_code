package tomasz.test.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import tomasz.test.services.UserService;
import tomasz.test.exceptions.AdminException;
import tomasz.test.exceptions.CustomException;
import org.springframework.http.ResponseEntity;
import tomasz.test.loggers.interfaces.ILogger;
import tomasz.test.loggers.adapters.ConsoleLoggerAdapter;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

  private final UserService userService;

  // usage L2 Adapter 5
  private final ILogger logger = new ConsoleLoggerAdapter();

  @GetMapping("/users")
  public String listUsers(Model model) {
    // usage L2 Adapter 6
    logger.info("Admin requested user list");
    model.addAttribute("users", userService.findAll());
    return "admin/users";
  }

  @PostMapping("/users/{userId}/role/{role}")
  @ResponseBody
  public ResponseEntity<?> toggleRole(@PathVariable Long userId, @PathVariable String role) {
    try {
      if (!isValidRole(role)) {
        throw AdminException.invalidOperation();
      }
      boolean hasRole = userService.toggleRole(userId, "ROLE_" + role.toUpperCase());
      // usage L2 Adapter 7
      logger.info("Role " + role + " toggled for user ID: " + userId + ". Has role now: " + hasRole);
      return ResponseEntity.ok().body(new ToggleResponse(hasRole));
    } catch (CustomException e) {
      // usage L2 Adapter 8
      logger.error("Role toggle error: " + e.getMessage());
      return ResponseEntity.status(e.getStatus()).body(e.getMessage());
    }
  }

  @DeleteMapping("/users/{id}")
  @ResponseBody
  public ResponseEntity<?> deleteUser(@PathVariable Long id) {
    try {
      if (isSuperAdmin(id)) {
        throw AdminException.cannotModifySuper();
      }
      userService.deleteUser(id);
      return ResponseEntity.ok().build();
    } catch (CustomException e) {
      return ResponseEntity.status(e.getStatus()).body(e.getMessage());
    }
  }

  private boolean isValidRole(String role) {
    return role.matches("^(ADMIN|USER|MODERATOR)$");
  }

  private boolean isSuperAdmin(Long userId) {
    return userService.findById(userId)
        .map(user -> user.getRoles().contains("ROLE_SUPERADMIN"))
        .orElse(false);
  }

  private record ToggleResponse(boolean hasRole) {
  }
}
