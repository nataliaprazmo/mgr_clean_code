package tomasz.test.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import tomasz.test.exceptions.CustomException;
import tomasz.test.exceptions.UserException;
import tomasz.test.models.user.User;
import tomasz.test.services.PostStateService;
import tomasz.test.services.UserService;

/**
 * Controller responsible for handling post state transitions
 * (publish, archive, draft)
 */
@Controller
@RequestMapping("/posts/state")
public class PostStateController extends BaseController {

    private final PostStateService postStateService;
    private final UserService userService;

    public PostStateController(
            PostStateService postStateService,
            UserService userService) {
        this.postStateService = postStateService;
        this.userService = userService;
    }

    @PostMapping("/{id}/publish")
    public String publishPost(@PathVariable Long id, Authentication authentication, Model model) {
        try {
            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(UserException::notFound);

            postStateService.publishPost(id, user);
            return "redirect:/posts/" + id;
        } catch (CustomException e) {
            return handleError(model, e, "redirect:/user/posts");
        }
    }

    @PostMapping("/{id}/archive") 
    public String archivePost(@PathVariable Long id, Authentication authentication, Model model) {
        try {
            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(UserException::notFound);

            postStateService.archivePost(id, user);
            return "redirect:/posts/" + id;
        } catch (CustomException e) {
            return handleError(model, e, "redirect:/user/posts");
        }
    }

    @PostMapping("/{id}/draft")
    public String draftPost(@PathVariable Long id, Authentication authentication, Model model) {
        try {
            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(UserException::notFound);

            postStateService.draftPost(id, user);
            return "redirect:/posts/" + id;
        } catch (CustomException e) {
            return handleError(model, e, "redirect:/user/posts");
        }
    }
}