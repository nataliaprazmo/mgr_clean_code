package tomasz.test.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tomasz.test.adapters.SpringJwtConfigAdapter;
import tomasz.test.config.interfaces.JwtConfig;
import tomasz.test.repositories.postRepository.CustomPostRepository;
import tomasz.test.repositories.postRepository.PostCacheProxy;
import tomasz.test.repositories.postRepository.PostRepository;
import tomasz.test.repositories.postRepository.PostRepositoryImple;
import tomasz.test.repositories.userRepository.CustomUserRepository;
import tomasz.test.repositories.userRepository.UserCacheProxy;
import tomasz.test.repositories.userRepository.UserRepository;
import tomasz.test.repositories.userRepository.UserRepositoryImple;

@Configuration
public class ApplicationConfig {
    // usage l2 Adapter
    @Bean
    public JwtConfig jwtConfig(SpringJwtConfig config) {
        return new SpringJwtConfigAdapter(config);
    }

    @Bean
    public CustomPostRepository postCacheProxy(PostRepository postRepository) {
        return new PostCacheProxy(new PostRepositoryImple(postRepository));
    }

    @Bean
    public UserRepository userCacheProxy(UserRepository userRepository) {
        // Direct use of UserRepository instead of wrapping it in UserRepositoryImple
        return new UserCacheProxy(userRepository);
    }
}
