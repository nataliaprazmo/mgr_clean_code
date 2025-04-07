package tomasz.test.services;

import tomasz.test.models.post.Post;
import tomasz.test.models.enums.PostStatus;
import tomasz.test.models.user.User;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface PostService {
    List<Post> findAll();

    Optional<Post> findById(Long id);

    boolean existsById(Long id);

    Post save(Post post);

    void deleteById(Long id);

    List<Post> findByCategory(Long categoryId);

    List<Post> findByUserAndStatus(User user, PostStatus status);

    List<Post> findAllByAuthor(User author);

    List<Post> findRecentPosts(int limit);

    long count();

    //    usage L3 flyweight
    Post addTagsToPost(Long postId, Set<String> tagNames);

    Post updatePostTags(Long postId, Set<String> tagNames);
}