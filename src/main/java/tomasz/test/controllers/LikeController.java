package tomasz.test.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import tomasz.test.exceptions.CustomException;
import tomasz.test.exceptions.PostException;
import tomasz.test.exceptions.UserException;
import tomasz.test.mediator.NotificationMediator;
import tomasz.test.models.Like;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;
import tomasz.test.services.LikeService;
import tomasz.test.services.PostService;
import tomasz.test.services.UserService;

import java.util.Map;

/**
 * Controller responsible for handling post like/dislike operations
 */
@Controller
@RequestMapping("/posts")
public class LikeController extends BaseController {

    private final LikeService likeService;
    private final PostService postService;
    private final UserService userService;
    private final NotificationMediator notificationMediator;

    public LikeController(
            LikeService likeService,
            PostService postService,
            UserService userService,
            NotificationMediator notificationMediator) {
        this.likeService = likeService;
        this.postService = postService;
        this.userService = userService;
        this.notificationMediator = notificationMediator;
    }

    @PostMapping("/{id}/like")
    @ResponseBody
    public ResponseEntity<?> likePost(@PathVariable Long id, Authentication authentication) {
        return handleLikeDislike(id, authentication, true);
    }

    @PostMapping("/{id}/dislike")
    @ResponseBody
    public ResponseEntity<?> dislikePost(@PathVariable Long id, Authentication authentication) {
        return handleLikeDislike(id, authentication, false);
    }

    private ResponseEntity<?> handleLikeDislike(Long postId, Authentication authentication, boolean isLike) {
        try {
            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(UserException::notFound);

            Post post = postService.findById(postId)
                    .orElseThrow(PostException::notFound);

            Like like = Like.customLikeBuilder()
                    .post(post)
                    .user(user)
                    .isLike(isLike)
                    .build();
                    
            likeService.toggleLike(like);
            
            // Notify users through mediator pattern
            notificationMediator.notifyPostLiked(post, like, user);

            // Log the action
            notifyObservers("User " + user.getUsername() + " " +
                    (isLike ? "liked" : "disliked") + " post: " + post.getTitle());

            return ResponseEntity.ok().body(Map.of(
                    "likes", post.getLikesCount(),
                    "dislikes", post.getDislikesCount()));
        } catch (CustomException e) {
            notifyObservers("Like/dislike operation failed: " + e.getMessage());
            return ResponseEntity.status(e.getStatus())
                    .body(Map.of("error", e.getMessage()));
        }
    }
}