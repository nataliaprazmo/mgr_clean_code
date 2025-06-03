package tomasz.test.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    // T9 nie powtarzanie kodu
    // Stałe ścieżek zasobów zamiast powtarzania "classpath:/static/"
    private static final String CLASSPATH_STATIC = "classpath:/static/";
    private static final String CLASSPATH_STATIC_CSS = CLASSPATH_STATIC + "css/";
    private static final String CLASSPATH_STATIC_JS = CLASSPATH_STATIC + "js/";
    private static final String CLASSPATH_STATIC_IMAGES = CLASSPATH_STATIC + "images/";

    @Override
    public void addViewControllers(@NonNull ViewControllerRegistry registry) {
        configureDefaultViews(registry);
    }

    // Wydzielenie metody dla lepszej organizacji kodu
    private void configureDefaultViews(ViewControllerRegistry registry) {
        registry.addViewController("/").setViewName("home");
        registry.addViewController("/login").setViewName("login");
        registry.addViewController("/error").setViewName("error");
    }

//    public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
//        registry.addResourceHandler("/static/**")
//                .addResourceLocations("classpath:/static/");
//        registry.addResourceHandler("/css/**")
//                .addResourceLocations("classpath:/static/css/");
//        registry.addResourceHandler("/js/**")
//                .addResourceLocations("classpath:/static/js/");
//        registry.addResourceHandler("/images/**")
//                .addResourceLocations("classpath:/static/images/");
//    }
    @Override
    public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
        configureResourceHandlers(registry);
    }

    // Wydzielenie konfiguracji zasobów do osobnej metody
    private void configureResourceHandlers(ResourceHandlerRegistry registry) {
        addResourceHandler(registry, "/static/**", CLASSPATH_STATIC);
        addResourceHandler(registry, "/css/**", CLASSPATH_STATIC_CSS);
        addResourceHandler(registry, "/js/**", CLASSPATH_STATIC_JS);
        addResourceHandler(registry, "/images/**", CLASSPATH_STATIC_IMAGES);
    }

    // T9 nie powtarzanie kodu
    // eliminacja powtarzalnego kodu dla każdego typu zasobu
    private void addResourceHandler(ResourceHandlerRegistry registry, String pathPattern, String location) {
        registry.addResourceHandler(pathPattern)
                .addResourceLocations(location);
    }
}
