package tomasz.test.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;
import tomasz.test.services.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final PostService postService;
    private final UserService userService;
    private final CategoryService categoryService;
    private final ContentFilterService contentFilterService;
    private final RecommendationService recommendationService;

    @GetMapping("/")
    public String home(Model model, Authentication authentication) {
        User currentUser = null;
        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            currentUser = userService.findByUsername(username).orElse(null);
        }

        //  usage L4 interpreter
        // Get recommended posts
        List<Post> recommendedPosts;
        if (currentUser != null) {
            recommendedPosts = recommendationService.getRecommendedPosts(currentUser, 4);
            // Apply content filtering
            recommendedPosts = contentFilterService.getFilteredPosts(currentUser, recommendedPosts);
            model.addAttribute("recommendedPosts", recommendedPosts);
        }

        // Add recent posts (limit to 4)
        model.addAttribute("recentPosts", postService.findRecentPosts(4));

        // Add categories
        model.addAttribute("categories", categoryService.findAll());

        // Add statistics
        model.addAttribute("totalPosts", postService.count());
        model.addAttribute("activeUsers", userService.count());
        model.addAttribute("totalCategories", categoryService.count());

        return "home";
    }
}
