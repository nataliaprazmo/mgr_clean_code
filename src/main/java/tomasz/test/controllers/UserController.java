package tomasz.test.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tomasz.test.models.factories.StandardUserFactory;
import tomasz.test.models.factories.UserFactory;
import tomasz.test.models.user.User;
import tomasz.test.services.CategoryService;
import tomasz.test.services.TagService;
import tomasz.test.services.UserService;

@Controller
@RequiredArgsConstructor
@RequestMapping("/user")
public class UserController {

    private final UserService userService;
    private final CategoryService categoryService;
    private final TagService tagService;

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("user", new User());
        return "user/register-form";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute("user") @Valid User userForm,
                           BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "user/register-form";
        }

        // usage L1 Factory 2
        UserFactory standardUserFactory = new StandardUserFactory();
        User user = standardUserFactory.createUser(
                userForm.getUsername(),
                userForm.getEmail(),
                userForm.getPassword());

        userService.saveUser(user);

        return "redirect:/login";
    }

    @GetMapping("/profile")
    public String userProfile(Model model, Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            userService.findByUsername(username).ifPresentOrElse(
                    user -> model.addAttribute("user", user),
                    () -> model.addAttribute("error", "User not found"));
        }
        return "user/profile";
    }

    //    usage L4 interpreter
    @GetMapping("/preferences")
    public String preferencesForm(Model model, Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            User user = userService.findByUsername(username).orElse(null);
            if (user != null) {
                model.addAttribute("user", user);
                model.addAttribute("categories", categoryService.findAll());
                model.addAttribute("tags", tagService.getAllTags());
            }
        }
        return "user/preferences";
    }

    @PostMapping("/preferences/filter")
    public String updateFilterPreferences(@RequestParam String contentFilterQuery,
                                          Authentication authentication,
                                          RedirectAttributes redirectAttributes) {
        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            userService.findByUsername(username).ifPresent(user -> {
                user.setContentFilterQuery(contentFilterQuery);
                userService.saveUser(user);
                redirectAttributes.addFlashAttribute("successMessage", "Content filter preferences updated successfully!");
            });
        }
        return "redirect:/user/preferences";
    }

    @PostMapping("/preferences/recommendation")
    public String updateRecommendationPreferences(@RequestParam String recommendationQuery,
                                                  Authentication authentication,
                                                  RedirectAttributes redirectAttributes) {
        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            userService.findByUsername(username).ifPresent(user -> {
                user.setRecommendationQuery(recommendationQuery);
                userService.saveUser(user);
                redirectAttributes.addFlashAttribute("successMessage", "Recommendation preferences updated successfully!");
            });
        }
        return "redirect:/user/preferences";
    }
}
