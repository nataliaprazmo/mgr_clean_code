package tomasz.test.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import tomasz.test.adapters.LoggerAdapter;
import tomasz.test.loggers.DatabaseLogger;
import tomasz.test.loggers.Logger;
import tomasz.test.models.Category;
import tomasz.test.models.User;
import tomasz.test.models.factories.AdminUserFactory;
import tomasz.test.models.factories.CategoryFactory;
import tomasz.test.models.factories.UserFactory;
import tomasz.test.models.tags.TagComponent;
import tomasz.test.services.CategoryService;
import tomasz.test.services.TagService;
import tomasz.test.services.UserService;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

  private final CategoryService categoryService;
  private final UserService userService;
  private final PasswordEncoder passwordEncoder;
  // usage L2 adapter
  Logger log = new LoggerAdapter(DatabaseLogger.getInstance());
    //  needed for L2 composite
    private final TagService tagService;

    public DataInitializer(CategoryService categoryService, UserService userService, PasswordEncoder passwordEncoder, TagService tagService) {
        this.categoryService = categoryService;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.tagService = tagService;
    }

    @Override
    public void run(String... args) {
        // Initialize admin user
        if (userService.findByUsername("admin123").isEmpty()) {
            String plainPassword = "admin123";
            String encodedPassword = passwordEncoder.encode(plainPassword);
            log.info("Creating admin user with encoded password: {}", encodedPassword);

            // usage L1 Factory 3
            UserFactory adminFactory = new AdminUserFactory();
            User admin = adminFactory.createUser("admin123", "admin@example.com", encodedPassword);

            try {
                User savedAdmin = userService.saveUser(admin);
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
                // usage L1 Factory 4
                Category category = CategoryFactory.createCategory(categoryName);
                categoryService.save(category);
            }
        }
    }
}
