package tomasz.test.facade;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import tomasz.test.exceptions.CustomException;
import tomasz.test.exceptions.PostException;
import tomasz.test.models.comment.Comment;
import tomasz.test.models.comment.CommentComponent;
import tomasz.test.models.post.Post;
import tomasz.test.models.tag.Tag;
import tomasz.test.models.tag.TagComponent;
import tomasz.test.models.user.User;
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

    @Autowired
    public ContentManagementFacade(
            PostService postService,
            CommentService commentService,
            TagService tagService) {
        this.postService = postService;
        this.commentService = commentService;
        this.tagService = tagService;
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
        // T9 jedna rola funkcji
        return convertToTagList(tagService.getAllTags());
    }

    private List<Tag> convertToTagList(List<TagComponent> tagComponents) {
        return tagComponents.stream()
                .filter(tag -> tag instanceof Tag)
                .map(tag -> (Tag) tag)
                .collect(Collectors.toList());
    }

//    public Comment addCommentToPost(Long postId, String content, User user) {
//        Post post = postService.findById(postId)
//                .orElseThrow(() -> new RuntimeException("Post not found"));
//
//        // Create a new comment with default constructor and set properties
//        Comment comment = new Comment();
//        comment.setContent(content);
//        comment.setAuthor(user);
//
//        // Save the comment using the CommentService and cast the result
//        CommentComponent savedComment = commentService.save(postId, comment);
//
//        // Make sure we're actually getting a Comment, not a different implementation
//        if (!(savedComment instanceof Comment)) {
//            throw new RuntimeException("Expected Comment type but got " + savedComment.getClass().getName());
//        }
//
//        return (Comment) savedComment;
//    }

    // Comment operations
    // wydzielenie różnych funkcjonalności do funkcji
    public Comment addCommentToPost(Long postId, String content, User user) {
        if(!checkIfPostExists(postId)){ throw PostException.notFound(); }
        Comment comment = createComment(content, user);
        return saveComment(postId, comment);
    }

    // T9 jedna rola funkcji
    private boolean checkIfPostExists(Long postId) {
        return postService.existsById(postId);
    }

    // T9 jedna rola funkcji
    private Comment createComment(String content, User user) {
        Comment comment = new Comment();
        comment.setContent(content);
        comment.setAuthor(user);
        return comment;
    }

    // T9 jedna rola funkcji
    private Comment saveComment(Long postId, Comment comment) {
        CommentComponent savedComment = commentService.save(postId, comment);
        validateCommentType(savedComment);
        return (Comment) savedComment;
    }

    // T9 jedna rola funkcji
    private void validateCommentType(CommentComponent commentComponent) {
        if (!(commentComponent instanceof Comment)) {
            throw new CustomException("Expected Comment type but got " + commentComponent.getClass().getName(), HttpStatus.BAD_REQUEST);
        }
    }
}
// Koniec, L3 Facade 1
