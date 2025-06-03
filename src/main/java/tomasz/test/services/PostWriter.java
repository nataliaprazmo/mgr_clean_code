package tomasz.test.services;

import tomasz.test.models.post.Post;

//t8 zasady3 - Segregowany interfejs odpowiedzialny tylko za zapisywanie postów
/**
 * Interfejs odpowiedzialny tylko za operacje zapisu postów
 * Implementacja zasady segregacji interfejsów (ISP)
 */
public interface PostWriter {
  /**
   * Zapisuje post
   */
  Post save(Post post);

  /**
   * Usuwa post po ID
   */
  void deleteById(Long id);
}
// end t8 zasady3
