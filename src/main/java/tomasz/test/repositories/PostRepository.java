package tomasz.test.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tomasz.test.models.Post;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {
    // Możemy dodać metody wyszukiwania np. findByTitleContainingIgnoreCase(String
    // title)
    List<Post> findByCategoryId(Long categoryId);
}