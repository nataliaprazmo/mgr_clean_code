package tomasz.test.commands.post;

import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import tomasz.test.commands.CommandInvoker;
import tomasz.test.decorators.BasePostContentDecorator;
import tomasz.test.decorators.DefaultPostContentFormatter;
import tomasz.test.decorators.PostContentFormatter;
import tomasz.test.exceptions.CustomException;
import tomasz.test.exceptions.PostException;
import tomasz.test.models.post.Post;
import tomasz.test.models.enums.PostStatus;
import tomasz.test.models.tag.Tag;
import tomasz.test.services.*;
import tomasz.test.state.DraftPostState;

import java.util.Set;
import java.util.stream.Collectors;

// start L4 command
public class DuplicatePostCommand extends PostCommand implements CommandInvoker.ResultProvider<Post> {
    private final TagUpdateService tagUpdateService;
    private final Long postId;
    private Post originalPost;
    private Post duplicatedPost;
    private final Set<String> tagNames;

    public DuplicatePostCommand(PostService postService,
                                UserService userService,
                                TagService tagService,
                                CategoryService categoryService,
                                TagUpdateService tagUpdateService,
                                Set<String> tagNames,
                                Authentication authentication,
                                Model model,
                                Long postId) {
        super(postService, userService, tagService, categoryService, authentication, model);
        this.tagUpdateService = tagUpdateService;
        this.tagNames = tagNames;
        this.postId = postId;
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
//        PostContentFormatter attributionDecorator = new BasePostContentDecorator(
//                new DefaultPostContentFormatter()) {
//            @Override
//            public String format(String content) {
//                String formattedContent = super.format(content);
//                return formattedContent + "\n\n---\n*Ten post jest duplikatem oryginalnego postu " +
//                        "utworzonego przez " + originalPost.getAuthor().getUsername() +
//                        " w dniu " + originalPost.getCreatedAt() + ".*";
//            }
//        };
//
//        String attributedContent = attributionDecorator.format(originalPost.getContent());
//
//        duplicatedPost = originalPost.clone();
//        duplicatedPost.setTitle("Copy of " + duplicatedPost.getTitle());
//        duplicatedPost.setContent(attributedContent);
//        // usage L5 state
//        duplicatedPost.setState(new DraftPostState());
//        duplicatedPost.setStatus(PostStatus.DRAFT);
//
//        if (!duplicatedPost.getTitle().startsWith("(Draft)")) {
//            duplicatedPost.setTitle("(Draft) " + duplicatedPost.getTitle());
//        }
//
//        postService.save(duplicatedPost);
//
//        //    usage L3 flyweight
//        Set<String> tagsToApply = tagNames;
//        if (tagsToApply == null || tagsToApply.isEmpty()) {
//            tagsToApply = originalPost.getTags().stream()
//                    .map(Tag::getName)
//                    .collect(Collectors.toSet());
//        }
//        tagUpdateService.handleTagsUpdate(duplicatedPost.getId(), tagsToApply);
//
//        model.addAttribute("message", "Post duplicated successfully");
//    }

    // T9 skrócenie metody
    // wydzielenie różnych funkcjonalności do funkcji
    @Override
    public void execute() throws CustomException {
        fetchOriginalPost();
        createDuplicatedPost();
        saveDuplicatedPost();
        applyTagsToPost();
        addSuccessMessage();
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
    private void createDuplicatedPost() {
        // usage L2 Decorator 3
        PostContentFormatter attributionDecorator = createAttributionDecorator();
        String attributedContent = attributionDecorator.format(originalPost.getContent());

        duplicatedPost = originalPost.clone();
        duplicatedPost.setTitle("Copy of " + duplicatedPost.getTitle());
        duplicatedPost.setContent(attributedContent);
        // usage L5 state
        duplicatedPost.setState(new DraftPostState());
        duplicatedPost.setStatus(PostStatus.DRAFT);

        if (!duplicatedPost.getTitle().startsWith("(Draft)")) {
            duplicatedPost.setTitle("(Draft) " + duplicatedPost.getTitle());
        }
    }

    // T9 jedna rola funkcji
    private PostContentFormatter createAttributionDecorator() {
        return new BasePostContentDecorator(new DefaultPostContentFormatter()) {
            @Override
            public String format(String content) {
                String formattedContent = super.format(content);
                return formattedContent + "\n\n---\n*Ten post jest duplikatem oryginalnego postu " +
                        "utworzonego przez " + originalPost.getAuthor().getUsername() +
                        " w dniu " + originalPost.getCreatedAt() + ".*";
            }
        };
    }

    // T9 jedna rola funkcji
    private void saveDuplicatedPost() {
        postService.save(duplicatedPost);
    }

    // T9 jedna rola funkcji
    private void applyTagsToPost() {
        //    usage L3 flyweight
        Set<String> tagsToApply = determineTagsToApply();
        tagUpdateService.handleTagsUpdate(duplicatedPost.getId(), tagsToApply);
    }

    // T9 jedna rola funkcji
    private Set<String> determineTagsToApply() {
        if (tagNames == null || tagNames.isEmpty()) {
            return originalPost.getTags().stream()
                    .map(Tag::getName)
                    .collect(Collectors.toSet());
        }
        return tagNames;
    }

    // T9 jedna rola funkcji
    private void addSuccessMessage() {
        model.addAttribute("message", "Post duplicated successfully");
    }

    @Override
    public void undo() throws CustomException {
        if (duplicatedPost != null) {
            postService.deleteById(duplicatedPost.getId());
        }
    }

    @Override
    public Post getResult() {
        return duplicatedPost;
    }
}
