package tomasz.test.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    /**
     * Serves the login page.
     *
     * @return The login page view.
     */
    @GetMapping("/login")
    public String loginPage() {
        return "login"; // templates/login.html
    }
}
