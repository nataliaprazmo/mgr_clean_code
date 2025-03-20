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
//        L2 composite - initialize tags
        // Initialize tags
        initializeTags();
    }

    private void initializeTags() {
        // Common tags for blog posts
        String[] commonTags = {
                "tutorial", "review", "opinion"
        };

        // Technology-specific tags
        String[] techTags = {
                "java", "python", "web-development"
        };

        try {
            initializeTagGroup("Common Tags", "General tags applicable to most content", commonTags);
            initializeTagGroup("Technology Tags", "Tags specific to technology content", techTags);
            log.info("Tag initialization completed successfully");
        } catch (Exception e) {
            log.error("Error initializing tags", e);
        }
    }

    private void initializeTagGroup(String groupName, String groupDescription, String[] tagNames) {
        if (tagGroupExists(groupName)) {
            return;
        }

        // Create the tag group
        tagService.createTagGroup(groupName, groupDescription);

        // Find the created group's ID
        Long groupId = findTagId(groupName);
        if (groupId == null) {
            log.warning("Could not find created tag group '{}'", groupName);
            return;
        }

        // Add tags to the group
        addTagsToGroup(tagNames, groupId);
    }

    private boolean tagGroupExists(String groupName) {
        List<TagComponent> existingTags = tagService.getAllTags();
        for (TagComponent tag : existingTags) {
            if (tag.getName().equals(groupName)) {
                return true;
            }
        }
        return false;
    }

    private void addTagsToGroup(String[] tagNames, Long groupId) {
        for (String tagName : tagNames) {
            try {
                // Create the tag if it doesn't exist
                tagService.createTag(tagName);

                // Find the tag ID
                Long tagId = findTagId(tagName);

                // Add tag to group if found
                if (tagId != null) {
                    tagService.addTagToGroup(tagId, groupId);
                }
            } catch (Exception e) {
                log.warning("Could not create or add tag '{}' to group: {}", tagName, e.getMessage());
            }
        }
    }

    private Long findTagId(String tagName) {
        for (TagComponent tag : tagService.getAllTags()) {
            if (tag.getName().equals(tagName)) {
                return tag.getId();
            }
        }
        return null;
    }

}
