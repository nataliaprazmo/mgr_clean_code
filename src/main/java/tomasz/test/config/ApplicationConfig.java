package tomasz.test.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tomasz.test.adapters.SpringJwtConfigAdapter;
import tomasz.test.config.interfaces.JwtConfig;

@Configuration
public class ApplicationConfig {
    //usage l2 Adapter
    @Bean
    public JwtConfig jwtConfig(SpringJwtConfig config) {
        return new SpringJwtConfigAdapter(config);
    }
}
