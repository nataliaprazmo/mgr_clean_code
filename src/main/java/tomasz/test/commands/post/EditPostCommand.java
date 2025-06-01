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
import tomasz.test.state.DraftPostState;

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

//    public void execute() throws CustomException {
//        originalPost = postService.findById(postId)
//                .orElseThrow(PostException::notFound);
//
//        if (!canEditPost(originalPost)) {
//            throw PostException.unauthorized();
//        }
//
//        // usage L2 Decorator 3
//        PostContentFormatter emojiFormatter = new EmojiDecorator(new DefaultPostContentFormatter());
//        String formattedTitle = emojiFormatter.format(updatedPostData.getTitle());
//        String formattedContent = emojiFormatter.format(updatedPostData.getContent());
//
//        // usage L5 state
//        updatedPost = originalPost.toBuilder()
//                .title(formattedTitle)
//                .content(formattedContent)
//                .category(updatedPostData.getCategory())
//                .status(originalPost.getStatus())
//                .build();
//
//        if (updatedPost.getState() instanceof DraftPostState &&
//                !updatedPost.getTitle().startsWith("(Draft)")) {
//            updatedPost.setTitle("(Draft) " + updatedPost.getTitle());
//        }
//
//        postService.save(updatedPost);
//        //    usage L3 flyweight
//        tagUpdateService.handleTagsUpdate(postId, tagNames);
//    }

    // T9 skrócenie metody
    // wydzielenie różnych funkcjonalności do funkcji
    @Override
    public void execute() throws CustomException {
        fetchOriginalPost();
        createUpdatedPost();
        saveUpdatedPost();
        updatePostTags();
    }

    // T9 jedna rola funkcji
    private void fetchOriginalPost() throws CustomException {
        originalPost = postService.findById(postId)
                .orElseThrow(PostException::notFound);

        if (!canEditPost(originalPost)) {
            throw PostException.unauthorized();
        }
    }

    // T9 jedna rola funkcji
    private void createUpdatedPost() {
        // usage L2 Decorator 3
        PostContentFormatter emojiFormatter = new EmojiDecorator(new DefaultPostContentFormatter());
        String formattedTitle = emojiFormatter.format(updatedPostData.getTitle());
        String formattedContent = emojiFormatter.format(updatedPostData.getContent());

        // usage L5 state
        updatedPost = originalPost.toBuilder()
                .title(formattedTitle)
                .content(formattedContent)
                .category(updatedPostData.getCategory())
                .status(originalPost.getStatus())
                .build();

        formatDraftTitle();
    }

    // T9 jedna rola funkcji
    private void formatDraftTitle() {
        if (updatedPost.getState() instanceof DraftPostState &&
                !updatedPost.getTitle().startsWith("(Draft)")) {
            updatedPost.setTitle("(Draft) " + updatedPost.getTitle());
        }
    }

    // T9 jedna rola funkcji
    private void saveUpdatedPost() {
        postService.save(updatedPost);
    }

    // T9 jedna rola funkcji
    private void updatePostTags() {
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
