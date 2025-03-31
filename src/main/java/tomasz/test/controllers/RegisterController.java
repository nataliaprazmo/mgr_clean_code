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
import tomasz.test.loggers.DatabaseLogger;
import tomasz.test.models.factories.StandardUserFactory;
import tomasz.test.models.factories.UserFactory;
import tomasz.test.models.user.User;
import tomasz.test.observers.LogObserver;
import tomasz.test.observers.LogSubject;
import tomasz.test.services.UserService;

import java.util.ArrayList;
import java.util.List;

@Controller
public class RegisterController implements LogSubject {

    private final UserService userService;
    private final List<LogObserver> observers = new ArrayList<>();

    public RegisterController(UserService userService) {
        this.userService = userService;
        observers.add(DatabaseLogger.getInstance());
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
                notifyObservers("Registration form has validation errors");
                return "user/register-form";
            }

            if (!userFromForm.getPassword().equals(confirmPassword)) {
                notifyObservers("Password confirmation failed for user: " + userFromForm.getUsername());
                throw LoginException.invalidCredentials();
            }

            // usage L1 Factory 2
            UserFactory standardUserFactory = new StandardUserFactory();
            User user = standardUserFactory.createUser(
                    userFromForm.getUsername(),
                    userFromForm.getEmail(),
                    userFromForm.getPassword());

            userService.registerUser(user);
            notifyObservers("User successfully registered: " + user.getUsername());
            redirectAttributes.addFlashAttribute("success", "Registration successful!");
            return "redirect:/login?registered";
        } catch (CustomException e) {
            notifyObservers("Registration failed: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "user/register-form";
        }
    }

    @Override
    public void subscribe(LogObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void unsubscribe(LogObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(String message) {
        for (LogObserver observer : observers) {
            observer.update(message);
        }
    }
}
