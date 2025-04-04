package tomasz.test.repositories.like;

import org.springframework.data.jpa.repository.JpaRepository;
import tomasz.test.models.Like;

import java.util.Optional;

public interface LikeRepository extends JpaRepository<Like, Long> {
    Optional<Like> findByPostIdAndUserId(Long postId, Long userId);
}
