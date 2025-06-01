package tomasz.test.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import tomasz.test.adapters.LoggerAdapter;
import tomasz.test.exceptions.AdminException;
import tomasz.test.factory.AdminUserFactory;
import tomasz.test.factory.CategoryFactory;
import tomasz.test.factory.UserFactory;
import tomasz.test.loggers.DatabaseLogger;
import tomasz.test.loggers.Logger;
import tomasz.test.models.category.Category;
import tomasz.test.models.user.User;
import tomasz.test.services.CategoryService;
import tomasz.test.services.UserService;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoryService categoryService;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    // usage L2 adapter
    private final Logger logger = new LoggerAdapter(DatabaseLogger.getInstance());

    // T9 jeden poziom abstrakcji top to bottom
    // Poziom L1 - deklaracje pól i stałych (najwyższy poziom abstrakcji)
    // tablica kategorii jako stała, aby wyeliminować "magiczną" tablicę w kodzie
    private static final String[] DEFAULT_CATEGORIES = {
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

    public DataInitializer(CategoryService categoryService, UserService userService, PasswordEncoder passwordEncoder) {
        this.categoryService = categoryService;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

//    public void run(String... args) {
//        // Initialize admin user
//        if (userService.findByUsername("admin123").isEmpty()) {
//            String plainPassword = "admin123";
//            String encodedPassword = passwordEncoder.encode(plainPassword);
//            log.info("Creating admin user with encoded password: {}", encodedPassword);
//
//            // usage L1 Factory 3
//            UserFactory adminFactory = new AdminUserFactory();
//            User admin = adminFactory.createUser("admin123", "admin@example.com", encodedPassword);
//
//            try {
//                User savedAdmin = userService.saveUser(admin);
//                log.info("Created admin user with roles: {} and password hash: {}",
//                        savedAdmin.getRoles(), savedAdmin.getPassword());
//            } catch (Exception e) {
//                log.error("Failed to create admin user", e);
//            }
//        } else {
//            log.debug("Admin user already exists");
//        }
//
//        // Initialize categories
//        String[] categories = {
//                "Technology",
//                "Travel",
//                "Food & Cooking",
//                "Health & Fitness",
//                "Business",
//                "Personal Development",
//                "Science",
//                "Arts & Culture",
//                "Books & Literature",
//                "Lifestyle"
//        };
//
//        for (String categoryName : categories) {
//            if (categoryService.findByName(categoryName).isEmpty()) {
//                // usage L1 Factory 4
//                Category category = CategoryFactory.createCategory(categoryName);
//                categoryService.save(category);
//            }
//        }
//    }

    // Poziom L2 - główna metoda publiczna
    // T9 skrócenie metody
    // wydzielenie różnych funkcjonalności do funkcji
    @Override
    public void run(String... args) {
        initializeAdminUser();
        initializeCategories();
    }

    // Poziom L3 - metody logiczne średniego poziomu
    // T9 jedna rola funkcji
    private void initializeAdminUser() {
        final String adminUsername = "admin123";

        if (userService.findByUsername(adminUsername).isEmpty()) {
            createAdminUser(adminUsername);
        } else {
            logger.debug("Admin user already exists");
        }
    }

    // Poziom L4 - metody bardziej szczegółowe
    // T9 jedna rola funkcji
    private void createAdminUser(String username) {
        // dla uproszczenia używamy tej samej wartości
        String encodedPassword = passwordEncoder.encode(username);
        logger.info("Creating admin user with encoded password: {}", encodedPassword);

        // usage L1 Factory 3
        UserFactory adminFactory = new AdminUserFactory();
        User admin = adminFactory.createUser(username, "admin@example.com", encodedPassword);

        saveAdminUser(admin);
    }

    // Poziom L5 - najbardziej szczegółowe operacje
    // T9 jedna rola funkcji
    public void saveAdminUser(User admin) {
        try {
            User savedAdmin = userService.saveUser(admin);
            logAdminCreationSuccess(savedAdmin);
        } catch (Exception e) {
            logger.error("Failed to create admin user", e);
            // Rzucenie wyjątku zamiast cichego logowania błędu
            throw AdminException.cannotCreateAdmin();
        }
    }

    // T9 jedna rola funkcji
    private void logAdminCreationSuccess(User savedAdmin) {
        logger.info("Created admin user with roles: {} and password hash: {}",
                savedAdmin.getRoles(), savedAdmin.getPassword());
    }

    // T9 jedna rola funkcji
    private void initializeCategories() {
        for (String categoryName : DEFAULT_CATEGORIES) {
            createCategoryIfNotExists(categoryName);
        }
    }

    // T9 jedna rola funkcji
    private void createCategoryIfNotExists(String categoryName) {
        if (categoryService.findByName(categoryName).isEmpty()) {
            // usage L1 Factory 4
            Category category = CategoryFactory.createCategory(categoryName);
            categoryService.save(category);
        }
    }
}
