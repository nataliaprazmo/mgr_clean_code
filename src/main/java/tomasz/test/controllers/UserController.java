package tomasz.test.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import tomasz.test.models.User;
import tomasz.test.services.UserService;
import tomasz.test.models.factories.UserFactory;
import tomasz.test.models.factories.StandardUserFactory;

@Controller
@RequiredArgsConstructor
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    /**
     * Displays the registration form.
     * 
     * @param model Model to pass attributes to the view.
     * @return The registration form view.
     */
    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("user", new User());
        return "user/register-form"; // templates/user/register-form.html
    }

    /**
     * Handles the submission of the registration form.
     * 
     * @param userForm      User object bound from the form.
     * @param bindingResult Validation results for the form inputs.
     * @return Redirect to the login page or return to the form if errors occur.
     */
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

        // Save the user to the database
        userService.saveUser(user);

        return "redirect:/login"; // Redirect to the login page
    }

    /**
     * Displays the profile of the authenticated user.
     * 
     * @param model          Model to pass attributes to the view.
     * @param authentication Authentication object to get the current user's
     *                       details.
     * @return The profile view or redirect to the login page if not authenticated.
     */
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
}
