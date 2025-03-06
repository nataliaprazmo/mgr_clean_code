package tomasz.test.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import tomasz.test.services.PostService;
import tomasz.test.services.UserService;
import tomasz.test.services.CategoryService;

@Controller
@RequiredArgsConstructor
public class HomeController {

  private final PostService postService;
  private final UserService userService;
  private final CategoryService categoryService;

  @GetMapping("/")
  public String home(Model model) {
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
