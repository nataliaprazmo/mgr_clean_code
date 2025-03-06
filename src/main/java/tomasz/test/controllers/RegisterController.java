package tomasz.test.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;
import tomasz.test.models.User;
import tomasz.test.services.UserService;
import tomasz.test.exceptions.CustomException;
import tomasz.test.exceptions.LoginException;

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
  public String registerUser(@Valid @ModelAttribute("user") User user,
      BindingResult result,
      String confirmPassword,
      RedirectAttributes redirectAttributes) {
    try {
      if (result.hasErrors()) {
        return "user/register-form";
      }

      if (!user.getPassword().equals(confirmPassword)) {
        throw LoginException.invalidCredentials();
      }

      userService.registerUser(user);
      redirectAttributes.addFlashAttribute("success", "Registration successful!");
      return "redirect:/login?registered";
    } catch (CustomException e) {
      redirectAttributes.addFlashAttribute("error", e.getMessage());
      return "user/register-form";
    }
  }
}
