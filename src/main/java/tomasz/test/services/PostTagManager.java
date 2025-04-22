package tomasz.test.services;

import tomasz.test.models.post.Post;

import java.util.Set;

//t8 zasady3 - Segregowany interfejs odpowiedzialny za zarządzanie tagami postów
/**
 * Interfejs odpowiedzialny za zarządzanie tagami postów
 * Implementacja zasady segregacji interfejsów (ISP)
 */
public interface PostTagManager {
  /**
   * Dodaje tagi do posta
   */
  Post addTagsToPost(Long postId, Set<String> tagNames);

  /**
   * Aktualizuje tagi posta
   */
  Post updatePostTags(Long postId, Set<String> tagNames);
}
// end t8 zasady3
