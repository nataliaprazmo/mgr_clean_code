package tomasz.test.commands.post;

import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import tomasz.test.commands.CommandInvoker;
import tomasz.test.decorators.DefaultPostContentFormatter;
import tomasz.test.decorators.EmojiDecorator;
import tomasz.test.decorators.PostContentFormatter;
import tomasz.test.exceptions.CustomException;
import tomasz.test.exceptions.PostException;
import tomasz.test.models.post.Post;
import tomasz.test.services.*;

import java.util.Set;

// start L4 command
public class EditPostCommand extends PostCommand implements CommandInvoker.ResultProvider<Post> {
    private final TagUpdateService tagUpdateService;
    private final Long postId;
    private final Post updatedPostData;
    private final Set<String> tagNames;
    private Post updatedPost;
    private Post originalPost;

    public EditPostCommand(PostService postService,
                           UserService userService,
                           TagService tagService,
                           CategoryService categoryService,
                           Authentication authentication,
                           Model model,
                           TagUpdateService tagUpdateService,
                           Long postId,
                           Post updatedPostData,
                           Set<String> tagNames) {
        super(postService, userService, tagService, categoryService, authentication, model);
        this.tagUpdateService = tagUpdateService;
        this.postId = postId;
        this.updatedPostData = updatedPostData;
        this.tagNames = tagNames;
    }

    @Override
    public void execute() throws CustomException {
        originalPost = postService.findById(postId)
                .orElseThrow(PostException::notFound);

        if (!canEditPost(originalPost)) {
            throw PostException.unauthorized();
        }

        // usage L2 Decorator 3
        PostContentFormatter emojiFormatter = new EmojiDecorator(new DefaultPostContentFormatter());
        String formattedTitle = emojiFormatter.format(updatedPostData.getTitle());
        String formattedContent = emojiFormatter.format(updatedPostData.getContent());

        updatedPost = originalPost.toBuilder()
                .title(formattedTitle)
                .content(formattedContent)
                .category(updatedPostData.getCategory())
                .build();

        postService.save(updatedPost);
        //    usage L3 flyweight
        tagUpdateService.handleTagsUpdate(postId, tagNames);
    }

    @Override
    public void undo() throws CustomException {
        if (originalPost != null) {
            postService.save(originalPost);
        }
    }

    @Override
    public Post getResult() {
        return updatedPost;
    }
}
