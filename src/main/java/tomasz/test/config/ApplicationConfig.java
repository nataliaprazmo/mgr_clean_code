package tomasz.test.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tomasz.test.adapters.SpringJwtConfigAdapter;
import tomasz.test.config.interfaces.JwtConfig;
import tomasz.test.repositories.post.CustomPostRepository;
import tomasz.test.repositories.post.PostCacheProxy;
import tomasz.test.repositories.post.PostRepository;
import tomasz.test.repositories.post.PostRepositoryImple;
import tomasz.test.repositories.user.CustomUserRepository;
import tomasz.test.repositories.user.UserCacheProxy;
import tomasz.test.repositories.user.UserRepository;
import tomasz.test.repositories.user.UserRepositoryImple;

@Configuration
public class ApplicationConfig {
    //usage l2 Adapter
    @Bean
    public JwtConfig jwtConfig(SpringJwtConfig config) {
        return new SpringJwtConfigAdapter(config);
    }

    @Bean
    public CustomPostRepository postCacheProxy(PostRepository postRepository) {
        return new PostCacheProxy(new PostRepositoryImple(postRepository));
    }

    @Bean
    public CustomUserRepository userCacheProxy(UserRepository userRepository) {
        return new UserCacheProxy(new UserRepositoryImple(userRepository));
    }
}
