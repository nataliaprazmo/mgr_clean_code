package tomasz.test.services;

import tomasz.test.models.Like;
import java.util.Optional;

public interface LikeService {
  Like toggleLike(Long postId, Long userId, boolean isLike);

  Optional<Like> findByPostAndUser(Long postId, Long userId);

  void deleteLike(Like like);
}
