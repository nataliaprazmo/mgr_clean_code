package tomasz.test.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tomasz.test.models.Like;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;
import tomasz.test.repositories.like.LikeRepository;
import tomasz.test.services.LikeValidationService;

import java.util.Optional;

// t7 zasady1: Nowa klasa odpowiedzialna tylko za walidację polubień
@Service
@RequiredArgsConstructor
public class LikeValidationServiceImpl implements LikeValidationService {

  private final LikeRepository likeRepository;

  @Override
  public void validateLike(Like like) {
    Post post = like.getPost();
    User user = like.getUser();

    if (post == null || user == null) {
      throw new RuntimeException("Post and User must be provided");
    }
  }

  @Override
  public Optional<Like> findExistingLike(Long postId, Long userId) {
    return likeRepository.findByPostIdAndUserId(postId, userId);
  }
}
// end t7 zasady1
