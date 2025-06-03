package tomasz.test.services;

import tomasz.test.models.post.Post;
import tomasz.test.models.enums.PostStatus;
import tomasz.test.models.user.User;

import java.util.List;
import java.util.Optional;

//t8 zasady3 - Segregowany interfejs odpowiedzialny tylko za operacje odczytu postów
/**
 * Interfejs odpowiedzialny tylko za operacje odczytu postów
 * Implementacja zasady segregacji interfejsów (ISP)
 */
public interface PostReader {
  /**
   * Pobiera wszystkie posty
   */
  List<Post> findAll();

  /**
   * Pobiera post po ID
   */
  Optional<Post> findById(Long id);

  /**
   * Sprawdza czy istnieje post o danym ID
   */
  boolean existsById(Long id);

  /**
   * Znajduje posty dla danej kategorii
   */
  List<Post> findByCategory(Long categoryId);

  /**
   * Znajduje posty dla użytkownika i statusu
   */
  List<Post> findByUserAndStatus(User user, PostStatus status);

  /**
   * Znajduje wszystkie posty autora
   */
  List<Post> findAllByAuthor(User author);

  /**
   * Pobiera najnowsze posty z limitem
   */
  List<Post> findRecentPosts(int limit);

  /**
   * Liczy wszystkie posty
   */
  long count();
}
// end t8 zasady3
