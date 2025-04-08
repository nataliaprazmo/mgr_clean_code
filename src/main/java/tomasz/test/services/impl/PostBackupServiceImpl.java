package tomasz.test.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tomasz.test.models.post.Post;
import tomasz.test.services.PostBackupService;
import tomasz.test.services.PostService;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

// needed for L1 prototype
@Service
@RequiredArgsConstructor
public class PostBackupServiceImpl implements PostBackupService {
    private final Map<Long, Post> backups = new HashMap<>();

    @Override
    public void createBackup(Post post) {
        // usage L1 prototype
        Post backup = post.clone();
        backups.put(post.getId(), backup);
    }

    @Override
    public Optional<Post> getBackup(Long postId) {
        return Optional.ofNullable(backups.get(postId));
    }

    @Override
    public boolean restoreBackup(Long postId, PostService postService) {
        if (backups.containsKey(postId)) {
            Post backup = backups.get(postId);
            Post currentPost = postService.findById(postId).orElse(null);
            if (currentPost != null) {
                // usage L1 builder
                Post restoredPost = currentPost.toBuilder()
                        .title(backup.getTitle())
                        .content(backup.getContent())
                        .category(backup.getCategory())
                        .createdAt(backup.getCreatedAt())
                        .build();
                postService.save(restoredPost);
                return true;
            }
            return false;
        }
        return false;
    }

    @Override
    public void clearBackup(Long postId) {
        backups.remove(postId);
    }
}
