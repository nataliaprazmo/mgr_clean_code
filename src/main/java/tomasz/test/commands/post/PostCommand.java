package tomasz.test.commands.post;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import tomasz.test.commands.Command;
import tomasz.test.exceptions.UserException;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;
import tomasz.test.services.CategoryService;
import tomasz.test.services.PostService;
import tomasz.test.services.TagService;
import tomasz.test.services.UserService;

// start L4 command - base command for post
@RequiredArgsConstructor
public abstract class PostCommand implements Command {
    protected final PostService postService;
    protected final UserService userService;
    protected final TagService tagService;
    protected final CategoryService categoryService;
    protected final Authentication authentication;
    protected final Model model;

    protected User getCurrentUser() throws UserException {
        return userService.findByUsername(authentication.getName())
                .orElseThrow(UserException::notFound);
    }

    protected boolean canEditPost(Post post) throws UserException {
        User user = getCurrentUser();
        return user.getRoles().contains("ROLE_ADMIN") ||
                post.getAuthor().getId().equals(user.getId());
    }
}
