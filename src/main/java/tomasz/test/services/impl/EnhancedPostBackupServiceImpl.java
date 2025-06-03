package tomasz.test.services.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tomasz.test.models.post.Post;
import tomasz.test.services.PostBackupService;
import tomasz.test.services.PostService;
import tomasz.test.storage.StorageService;

import java.util.Optional;

/**
 * Ulepszona implementacja serwisu kopii zapasowych postów, korzystająca z
 * usługi przechowywania
 * Implementacja zasady odwracania zależności (DIP)
 */
@Service
public class EnhancedPostBackupServiceImpl implements PostBackupService {

  // Zależność od abstrakcji, nie konkretnej implementacji
  private final StorageService<Long, Post> storageService;

  @Autowired
  public EnhancedPostBackupServiceImpl(StorageService<Long, Post> storageService) {
    this.storageService = storageService;
  }

  @Override
  public void createBackup(Post post) {
    Post backup = post.clone(); // Wykorzystanie wzorca Prototype
    storageService.store(post.getId(), backup);
  }

  @Override
  public Optional<Post> getBackup(Long postId) {
    return storageService.retrieve(postId);
  }

  @Override
  public boolean restoreBackup(Long postId, PostService postService) {
    Optional<Post> backupOpt = getBackup(postId);

    if (backupOpt.isPresent()) {
      Post backup = backupOpt.get();
      Post currentPost = postService.findById(postId).orElse(null);

      if (currentPost != null) {
        Post restoredPost = currentPost.toBuilder()
            .title(backup.getTitle())
            .content(backup.getContent())
            .category(backup.getCategory())
            .createdAt(backup.getCreatedAt())
            .build();

        postService.save(restoredPost);
        return true;
      }
    }

    return false;
  }

  @Override
  public void clearBackup(Long postId) {
    storageService.remove(postId);
  }
}
