package tomasz.test.controllers;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tomasz.test.exceptions.CustomException;
import tomasz.test.exceptions.LoginException;
import tomasz.test.models.factories.StandardUserFactory;
import tomasz.test.models.factories.UserFactory;
import tomasz.test.models.user.User;
import tomasz.test.services.UserService;

@Controller
public class RegisterController {

    private final UserService userService;

    public RegisterController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "user/register-form";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") User userFromForm,
                               BindingResult result,
                               String confirmPassword,
                               RedirectAttributes redirectAttributes) {
        try {
            if (result.hasErrors()) {
                return "user/register-form";
            }

            if (!userFromForm.getPassword().equals(confirmPassword)) {
                throw LoginException.invalidCredentials();
            }

            // usage L1 Factory 2
            UserFactory standardUserFactory = new StandardUserFactory();
            User user = standardUserFactory.createUser(
                    userFromForm.getUsername(),
                    userFromForm.getEmail(),
                    userFromForm.getPassword());

            userService.registerUser(user);
            redirectAttributes.addFlashAttribute("success", "Registration successful!");
            return "redirect:/login?registered";
        } catch (CustomException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "user/register-form";
        }
    }
}
