package tomasz.test.services;

import tomasz.test.models.post.Post;

import java.util.Optional;

// needed for L1 prototype

public interface PostBackupService {
    public void createBackup(Post post);

    public Optional<Post> getBackup(Long postId);

    public boolean restoreBackup(Long postId, PostService postService);

    public void clearBackup(Long postId);
}
