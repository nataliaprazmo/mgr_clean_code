package tomasz.test.services;

import tomasz.test.models.Like;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;

import java.util.Optional;

// t7 zasady1: Interfejs dla serwisu walidacji polubień
public interface LikeValidationService {

  /**
   * Waliduje polubienie pod kątem poprawności danych
   * 
   * @param like Polubienie do zwalidowania
   * @throws RuntimeException jeśli walidacja się nie powiedzie
   */
  void validateLike(Like like);

  /**
   * Znajduje istniejące polubienie dla posta i użytkownika
   * 
   * @param postId ID posta
   * @param userId ID użytkownika
   * @return Optional z polubieniem lub pusty, jeśli nie istnieje
   */
  Optional<Like> findExistingLike(Long postId, Long userId);
}
// end t7 zasady1
