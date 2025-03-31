package tomasz.test.facade;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tomasz.test.models.comments.Comment;
import tomasz.test.models.comments.CommentComponent;
import tomasz.test.models.post.Post;
import tomasz.test.models.tags.Tag;
import tomasz.test.models.user.User;
import tomasz.test.services.CategoryService;
import tomasz.test.services.CommentService;
import tomasz.test.services.PostService;
import tomasz.test.services.TagService;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

// start L3 Facade 1
@Component
public class ContentManagementFacade {

    private final PostService postService;
    private final CommentService commentService;
    private final TagService tagService;
    private final CategoryService categoryService;

    @Autowired
    public ContentManagementFacade(
            PostService postService,
            CommentService commentService,
            TagService tagService,
            CategoryService categoryService) {
        this.postService = postService;
        this.commentService = commentService;
        this.tagService = tagService;
        this.categoryService = categoryService;
    }

    // Post operations
    public List<Post> getAllPosts() {
        return postService.findAll();
    }

    public List<Post> getAllUserPosts(User user) { return postService.findAllByAuthor(user); }

    public Optional<Post> getPostById(Long id) {
        return postService.findById(id);
    }

    public Post savePost(Post post) {
        return postService.save(post);
    }

    // Tag operations
    public List<Tag> getAllTags() {
        // Convert TagComponent list to Tag list
        return tagService.getAllTags().stream()
                .filter(tag -> tag instanceof Tag)
                .map(tag -> (Tag) tag)
                .collect(Collectors.toList());
    }

    // Comment operations
    public Comment addCommentToPost(Long postId, String content, User user) {
        Post post = postService.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        // Create a new comment with default constructor and set properties
        Comment comment = new Comment();
        comment.setContent(content);
        comment.setAuthor(user);

        // Save the comment using the CommentService and cast the result
        CommentComponent savedComment = commentService.save(postId, comment);

        // Make sure we're actually getting a Comment, not a different implementation
        if (!(savedComment instanceof Comment)) {
            throw new RuntimeException("Expected Comment type but got " + savedComment.getClass().getName());
        }

        return (Comment) savedComment;
    }
}
// Koniec, L3 Facade 1
