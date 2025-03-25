package tomasz.test.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tomasz.test.repositories.postRepository.PostRepository;
import tomasz.test.services.SearchService;
import tomasz.test.services.impl.SearchServiceImpl;

// needed for L4 interpreter
@Configuration
public class SearchConfig {
    @Bean
    public SearchService searchService(PostRepository postRepository) {
        return new SearchServiceImpl(postRepository);
    }
}
