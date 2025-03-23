package tomasz.test.repositories.postRepository;

import org.springframework.data.jpa.repository.JpaRepository;
import tomasz.test.models.Post;

import java.util.List;

public interface CustomPostRepository  {
    List<Post> findByCategoryId(Long categoryId);
}