package tomasz.test.controllers;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import tomasz.test.exceptions.CustomException;
import tomasz.test.exceptions.PostException;
import tomasz.test.exceptions.UserException;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;
import tomasz.test.services.PostHistoryService;
import tomasz.test.services.PostService;
import tomasz.test.services.UserService;

/**
 * Controller specifically for post history operations
 * Implements the Memento pattern functionality
 */
@Controller
@RequestMapping("/posts/history")
public class PostHistoryController extends BaseController {

    private final PostService postService;
    private final PostHistoryService postHistoryService;
    private final UserService userService;

    public PostHistoryController(
            PostService postService,
            @Qualifier("postHistoryServiceImpl") PostHistoryService postHistoryService,
            UserService userService) {
        this.postService = postService;
        this.postHistoryService = postHistoryService;
        this.userService = userService;
    }

    @GetMapping("/{id}")
    public String viewPostHistory(@PathVariable Long id, Model model, Authentication authentication) {
        try {
            User user = userService.findByUsername(authentication.getName()).orElseThrow(UserException::notFound);
            Post post = postService.findById(id)
                    .orElseThrow(PostException::notFound);

            if (!canEditPost(post, user)) {
                throw PostException.unauthorized();
            }

            model.addAttribute("post", post);
            model.addAttribute("postHistory", postHistoryService.getHistory(id));

            notifyObservers("Post history viewed for post ID: " + id + " by user: " + authentication.getName());
            return "posts/post-history";
        } catch (CustomException e) {
            return handleError(model, e, "redirect:/posts");
        }
    }

    @PostMapping("/{id}/restore/{versionIndex}")
    public String restorePostVersion(
            @PathVariable Long id,
            @PathVariable int versionIndex,
            Authentication authentication,
            Model model) {
        try {
            User user = userService.findByUsername(authentication.getName()).orElseThrow(UserException::notFound);
            Post post = postService.findById(id)
                    .orElseThrow(PostException::notFound);

            if (!canEditPost(post, user)) {
                throw PostException.unauthorized();
            }

            boolean restored = postHistoryService.restoreState(post, versionIndex);

            if (restored) {
                notifyObservers("Post restored to version " + versionIndex + " for post ID: " + id +
                        " by user: " + authentication.getName());
                model.addAttribute("message", "Post restored to previous version successfully");
            } else {
                notifyObservers("Failed to restore post to version " + versionIndex + " for post ID: " + id);
                model.addAttribute("error", "Failed to restore post to requested version");
            }
            return "redirect:/posts/" + id;
        } catch (CustomException e) {
            return handleError(model, e, "redirect:/posts");
        }
    }
}