package tomasz.test.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {
    // Stałe dla eliminacji magicznych ciągów znaków
    private static final String API_PATH_PREFIX = "/api/";
    private static final String LOGIN_PATH = "/login";
    private static final String UNAUTHORIZED_MESSAGE = "Unauthorized";

//    public void commence(HttpServletRequest request, HttpServletResponse response,
//                         AuthenticationException authException) throws IOException, ServletException {
//        // Check if it's an API request
//        if (request.getRequestURI().startsWith("/api/")) {
//            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
//        } else {
//            // Redirect to login page for web requests
//            response.sendRedirect("/login");
//        }
//    }

    // wydzielenie różnych funkcjonalności do funkcji
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {
        if (isApiRequest(request)) {
            sendUnauthorizedError(response);
        } else {
            redirectToLoginPage(response);
        }
    }

    // T9 jedna rola funkcji
    private boolean isApiRequest(HttpServletRequest request) {
        return request.getRequestURI().startsWith(API_PATH_PREFIX);
    }

    // T9 jedna rola funkcji
    private void sendUnauthorizedError(HttpServletResponse response) throws IOException {
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, UNAUTHORIZED_MESSAGE);
    }

    // T9 jedna rola funkcji
    private void redirectToLoginPage(HttpServletResponse response) throws IOException {
        response.sendRedirect(LOGIN_PATH);
    }
}
