package tomasz.test.commands.post;

import lombok.Getter;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import tomasz.test.commands.CommandInvoker;
import tomasz.test.decorators.DefaultPostContentFormatter;
import tomasz.test.decorators.EmojiDecorator;
import tomasz.test.decorators.PostContentFormatter;
import tomasz.test.exceptions.CustomException;
import tomasz.test.models.post.Post;
import tomasz.test.models.enums.PostStatus;
import tomasz.test.models.user.User;
import tomasz.test.renderers.ContentRenderer;
import tomasz.test.renderers.PostRenderer;
import tomasz.test.renderers.SanitizedHtmlRenderer;
import tomasz.test.services.CategoryService;
import tomasz.test.services.PostService;
import tomasz.test.services.TagService;
import tomasz.test.services.UserService;

import java.util.Set;

// start L4 command
public class CreatePostCommand extends PostCommand implements CommandInvoker.ResultProvider<Post> {
    private final Post postData;
    private final Set<String> tagNames;
    // T9 znacząca nazwa
    // private final boolean publish;
    private final boolean shouldPublish;
    @Getter
    private Post createdPost;

    public CreatePostCommand(boolean shouldPublish,
                             PostService postService,
                             UserService userService,
                             TagService tagService,
                             CategoryService categoryService,
                             Authentication authentication,
                             Model model,
                             Post postData,
                             Set<String> tagNames) {
        super(postService, userService, tagService, categoryService, authentication, model);
        this.postData = postData;
        this.tagNames = tagNames;
        this.shouldPublish = shouldPublish;
    }

//    public void execute() throws CustomException {
//        User currentUser = getCurrentUser();
//
//        // usage L2 Decorator 2
//        PostContentFormatter emojiFormatter = new EmojiDecorator(new DefaultPostContentFormatter());
//        String formattedTitle = emojiFormatter.format(postData.getTitle());
//        String formattedContent = emojiFormatter.format(postData.getContent());
//
//        // usage L2 Bridge 3
//        ContentRenderer sanitizer = new PostRenderer(new SanitizedHtmlRenderer());
//        String sanitizedContent = sanitizer.render(formattedContent);
//
//        // usage L5 state
//        createdPost = Post.customBuilder()
//                .title(formattedTitle)
//                .content(sanitizedContent)
//                .category(postData.getCategory())
//                .author(currentUser)
//                .status(PostStatus.DRAFT)
//                .build();
//
//        // save and publish
//        if(publish) {
//            createdPost = createdPost.publish(currentUser);
//        }
//
//        postService.save(createdPost);
//
//        //    usage L3 flyweight
//        if (tagNames != null && !tagNames.isEmpty()) {
//            postService.addTagsToPost(createdPost.getId(), tagNames);
//        }
//    }

    // T9 skrócenie metody
    // wydzielenie różnych funkcjonalności do funkcji
    @Override
    public void execute() throws CustomException {
        User currentUser = getCurrentUser();

        createdPost = createFormattedPost(currentUser);
        savePost(currentUser);
        addTagsToPost();
    }

    // T9 jedna rola funkcji
    private Post createFormattedPost(User currentUser) {
        // usage L2 Decorator 2
        PostContentFormatter emojiFormatter = new EmojiDecorator(new DefaultPostContentFormatter());
        String formattedTitle = emojiFormatter.format(postData.getTitle());
        String formattedContent = emojiFormatter.format(postData.getContent());

        // usage L2 Bridge 3
        ContentRenderer sanitizer = new PostRenderer(new SanitizedHtmlRenderer());
        String sanitizedContent = sanitizer.render(formattedContent);

        // usage L5 state
        return Post.customBuilder()
                .title(formattedTitle)
                .content(sanitizedContent)
                .category(postData.getCategory())
                .author(currentUser)
                .status(PostStatus.DRAFT)
                .build();
    }

    private void savePost(User currentUser) {
        if(shouldPublish) {
            createdPost = createdPost.publish(currentUser);
        }

        postService.save(createdPost);
    }

    // T9 jedna rola funkcji
    private void addTagsToPost() {
        //    usage L3 flyweight
        if (tagNames != null && !tagNames.isEmpty()) {
            postService.addTagsToPost(createdPost.getId(), tagNames);
        }
    }

    @Override
    public void undo() throws CustomException {
        if (createdPost != null) {
            postService.deleteById(createdPost.getId());
        }
    }

    @Override
    public Post getResult() {
        return createdPost;
    }
}