package tomasz.test.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    // Stałe dla eliminacji magicznych ciągów znaków
    private static final String API_AUTH_PATH = "/api/auth/";
    private static final String LOGIN_PATH = "/login";
    private static final String REGISTER_PATH = "/register";
    private static final String CSS_PATH = "/css/";
    private static final String JS_PATH = "/js/";
    private static final String IMAGES_PATH = "/images/";
    private static final String STATIC_PATH = "/static/";
    private static final String BEARER_PREFIX = "Bearer ";
    private static final String JWT_COOKIE_NAME = "jwt_token";
    // T9 wyeliminowanie magicznej liczby
    private static final int BEARER_PREFIX_LENGTH = 7;

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    // wydzielenie różnych funkcjonalności do funkcji
    @Override
    protected boolean shouldNotFilter(@NonNull HttpServletRequest request) {
        String path = request.getRequestURI();
        return isPublicPath(path);
    }

    // T9 jedna rola funkcji
    private boolean isPublicPath(String path) {
        return path.startsWith(API_AUTH_PATH) ||
                path.equals(LOGIN_PATH) ||
                path.equals(REGISTER_PATH) ||
                isStaticResourcePath(path);
    }

    // T9 jedna rola funkcji
    private boolean isStaticResourcePath(String path) {
        return path.startsWith(CSS_PATH) ||
                path.startsWith(JS_PATH) ||
                path.startsWith(IMAGES_PATH) ||
                path.startsWith(STATIC_PATH);
    }

//    protected void doFilterInternal(@NonNull HttpServletRequest request,
//                                    @NonNull HttpServletResponse response,
//                                    @NonNull FilterChain filterChain)
//            throws ServletException, IOException {
//
//        String jwt = extractToken(request);
//        log.debug("Processing JWT token: {}", jwt);
//
//        if (jwt != null && SecurityContextHolder.getContext().getAuthentication() == null) {
//            try {
//                String username = jwtUtil.extractUsername(jwt);
//                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
//
//                if (jwtUtil.validateToken(jwt)) {
//                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
//                            userDetails,
//                            null,
//                            userDetails.getAuthorities());
//                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
//                    SecurityContextHolder.getContext().setAuthentication(authentication);
//                    log.debug("Authentication set for user: {}", username);
//                }
//            } catch (Exception e) {
//                log.error("Authentication error: {}", e.getMessage());
//            }
//        }
//
//        filterChain.doFilter(request, response);
//    }

    // T9 skrócenie metody
    // wydzielenie różnych funkcjonalności do funkcji
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        String jwt = extractToken(request);
        log.debug("Processing JWT token: {}", jwt);

        if (isValidAndNeedsAuthentication(jwt)) {
            authenticateWithToken(jwt, request);
        }

        filterChain.doFilter(request, response);
    }

    // T9 jedna rola funkcji
    private boolean isValidAndNeedsAuthentication(String jwt) {
        return jwt != null && SecurityContextHolder.getContext().getAuthentication() == null;
    }

    // T9 jedna rola funkcji
    private void authenticateWithToken(String jwt, HttpServletRequest request) {
        try {
            String username = jwtUtil.extractUsername(jwt);
            if (username != null) {
                setAuthentication(username, jwt, request);
            }
        } catch (Exception e) {
            log.error("Authentication error: {}", e.getMessage());
        }
    }

    // T9 jedna rola funkcji
    private void setAuthentication(String username, String jwt, HttpServletRequest request) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

        if (jwtUtil.validateToken(jwt)) {
            UsernamePasswordAuthenticationToken authentication = createAuthentication(userDetails, request);
            SecurityContextHolder.getContext().setAuthentication(authentication);
            log.debug("Authentication set for user: {}", username);
        }
    }

    // T9 jedna rola funkcji
    private UsernamePasswordAuthenticationToken createAuthentication(
            UserDetails userDetails,
            HttpServletRequest request
    ) {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities());
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        return authentication;
    }

//    private String extractToken(HttpServletRequest request) {
//        String bearerToken = request.getHeader(HttpHeaders.AUTHORIZATION);
//        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
//            return bearerToken.substring(7);
//        }
//
//        Cookie[] cookies = request.getCookies();
//        if (cookies != null) {
//            for (Cookie cookie : cookies) {
//                if ("jwt_token".equals(cookie.getName())) {
//                    try {
//                        String token = URLDecoder.decode(cookie.getValue(), StandardCharsets.UTF_8);
//                        if (token.startsWith("Bearer ")) {
//                            return token.substring(7);
//                        }
//                        return token;
//                    } catch (Exception e) {
//                        log.error("Error decoding token", e);
//                    }
//                }
//            }
//        }
//
//        log.debug("No token found in request");
//        return null;
//    }

    // T9 skrócenie metody
    // T9 jedna rola funkcji
    private String extractToken(HttpServletRequest request) {
        String tokenFromHeader = extractTokenFromHeader(request);
        if (tokenFromHeader != null) {
            return tokenFromHeader;
        }

        return extractTokenFromCookies(request);
    }

    // T9 jedna rola funkcji
    private String extractTokenFromHeader(HttpServletRequest request) {
        String bearerToken = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(BEARER_PREFIX)) {
            return bearerToken.substring(BEARER_PREFIX_LENGTH);
        }
        return null;
    }

    // T9 jedna rola funkcji
    private String extractTokenFromCookies(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            log.debug("No cookies found in request");
            return null;
        }

        for (Cookie cookie : cookies) {
            if (JWT_COOKIE_NAME.equals(cookie.getName())) {
                return decodeTokenFromCookie(cookie);
            }
        }

        log.debug("No token found in request");
        return null;
    }

    // T9 jedna rola funkcji
    private String decodeTokenFromCookie(Cookie cookie) {
        try {
            String token = URLDecoder.decode(cookie.getValue(), StandardCharsets.UTF_8);
            if (token.startsWith(BEARER_PREFIX)) {
                return token.substring(BEARER_PREFIX_LENGTH);
            }
            return token;
        } catch (Exception e) {
            log.error("Error decoding token", e);
            return null;
        }
    }
}
