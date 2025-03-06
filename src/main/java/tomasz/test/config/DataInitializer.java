package tomasz.test.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import tomasz.test.models.Category;
import tomasz.test.models.User;
import tomasz.test.services.CategoryService;
import tomasz.test.services.UserService;

import java.util.HashSet;
import java.util.Set;

@Component
@Slf4j
public class DataInitializer implements CommandLineRunner {

  private final CategoryService categoryService;
  private final UserService userService;
  private final PasswordEncoder passwordEncoder;

  public DataInitializer(CategoryService categoryService, UserService userService, PasswordEncoder passwordEncoder) {
    this.categoryService = categoryService;
    this.userService = userService;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  public void run(String... args) {
    // Initialize admin user
    if (userService.findByUsername("admin123").isEmpty()) {
      Set<String> adminRoles = new HashSet<>();
      adminRoles.add("ROLE_ADMIN");
      adminRoles.add("ROLE_USER");

      String plainPassword = "admin123";
      String encodedPassword = passwordEncoder.encode(plainPassword);
      log.info("Creating admin user with encoded password: {}", encodedPassword);

      User admin = User.builder()
          .username("admin123")
          .password(encodedPassword)
          .email("admin@example.com")
          .roles(adminRoles)
          .build();

      try {
        User savedAdmin = userService.saveUser(admin); // Save directly to avoid double encoding
        log.info("Created admin user with roles: {} and password hash: {}",
            savedAdmin.getRoles(), savedAdmin.getPassword());
      } catch (Exception e) {
        log.error("Failed to create admin user", e);
      }
    } else {
      log.debug("Admin user already exists");
    }

    // Initialize categories
    String[] categories = {
        "Technology",
        "Travel",
        "Food & Cooking",
        "Health & Fitness",
        "Business",
        "Personal Development",
        "Science",
        "Arts & Culture",
        "Books & Literature",
        "Lifestyle"
    };

    for (String categoryName : categories) {
      if (categoryService.findByName(categoryName).isEmpty()) {
        Category category = new Category();
        category.setName(categoryName);
        categoryService.save(category);
      }
    }
  }
}
