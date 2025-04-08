package tomasz.test.services.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import tomasz.test.exceptions.PostException;
import tomasz.test.models.post.Post;
import tomasz.test.models.enums.PostStatus;
import tomasz.test.models.tag.Tag;
import tomasz.test.models.user.User;
import tomasz.test.repositories.post.PostRepository;
import tomasz.test.services.PostService;
import tomasz.test.services.TagService;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {
    private final PostRepository postRepository;
    //  usage L3 flyweight
    private final TagService tagService;

    @Override
    public List<Post> findAll() {
        return postRepository.findAll();
    }

    @Override
    public Optional<Post> findById(Long id) {
        return postRepository.findById(id);
    }

    @Override
    public boolean existsById(Long id) { return postRepository.existsById(id); };

    @Override
    public Post save(Post post) {
        return postRepository.save(post);
    }

    @Override
    public void deleteById(Long id) {
        postRepository.deleteById(id);
    }

    @Override
    public List<Post> findByCategory(Long categoryId) {
        return postRepository.findByCategoryId(categoryId);
    }

    @Override
    public List<Post> findByUserAndStatus(User user, PostStatus status) {
        return postRepository.findByAuthorAndStatus(user, status);
    }

    @Override
    public List<Post> findAllByAuthor(User author) {
        return postRepository.findAllByAuthor(author);
    }

    @Override
    public List<Post> findRecentPosts(int limit) {
        return postRepository.findAll(
                PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt"))).getContent();
    }

    @Override
    public long count() {
        return postRepository.count();
    }

    //  usage L3 flyweight
    @Override
    @Transactional
    public Post addTagsToPost(Long postId, Set<String> tagNames) {
        Post post = postRepository.findById(postId)
                .orElseThrow(PostException::notFound);

        Set<Tag> tags = tagService.getOrCreateTags(tagNames);

        tags.forEach(post::addTag);
        return postRepository.save(post);
    }

    @Override
    @Transactional
    public Post updatePostTags(Long postId, Set<String> tagNames) {
        Post post = postRepository.findById(postId)
                .orElseThrow(PostException::notFound);

        Set<Tag> existingTags = new HashSet<>(post.getTags());
        existingTags.forEach(post::removeTag);

        return addTagsToPost(postId, tagNames);
    }
}
