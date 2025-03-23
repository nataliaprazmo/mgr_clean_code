package tomasz.test.repositories.postRepository;

import org.springframework.data.jpa.repository.JpaRepository;
import tomasz.test.models.Post;

public interface PostRepository extends JpaRepository<Post, Long>, CustomPostRepository{
}
