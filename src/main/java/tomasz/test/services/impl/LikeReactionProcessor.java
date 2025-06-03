package tomasz.test.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tomasz.test.models.Like;
import tomasz.test.repositories.like.LikeRepository;
import tomasz.test.services.LikeValidationService;
import tomasz.test.services.ReactionProcessor;

import java.util.Optional;

// t7 zasady2: Procesor dla standardowych polubień (like)
@Component
@RequiredArgsConstructor
public class LikeReactionProcessor implements ReactionProcessor {

  private final LikeRepository likeRepository;
  private final LikeValidationService likeValidationService;

  @Override
  public Like processReaction(Like like) {
    likeValidationService.validateLike(like);

    Optional<Like> existingLike = likeValidationService.findExistingLike(
        like.getPost().getId(),
        like.getUser().getId());

    if (existingLike.isPresent()) {
      Like existingLikeObj = existingLike.get();
      if (existingLikeObj.isLike() == like.isLike()) {
        // Usunięcie istniejącego polubienia (toggle)
        likeRepository.delete(existingLikeObj);
        return null;
      } else {
        // Zmiana typu polubienia (z like na dislike lub odwrotnie)
        existingLikeObj.setLike(like.isLike());
        return likeRepository.save(existingLikeObj);
      }
    }

    // Dodanie nowego polubienia
    return likeRepository.save(like);
  }

  @Override
  public boolean canProcess(boolean isLike) {
    return true; // Obsługuje zarówno like jak i dislike
  }
}
// end t7 zasady2
