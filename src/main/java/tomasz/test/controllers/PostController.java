package tomasz.test.controllers;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import tomasz.test.adapters.LoggerAdapter;
import tomasz.test.commands.CommandInvoker;
import tomasz.test.commands.post.CreatePostCommand;
import tomasz.test.commands.post.DuplicatePostCommand;
import tomasz.test.commands.post.EditPostCommand;
import tomasz.test.decorators.PostContentFormatter;
import tomasz.test.exceptions.CustomException;
import tomasz.test.exceptions.PostException;
import tomasz.test.exceptions.UserException;
import tomasz.test.facade.ContentManagementFacade;
import tomasz.test.loggers.DatabaseLogger;
import tomasz.test.loggers.Logger;
import tomasz.test.models.enums.PostStatus;
import tomasz.test.models.post.Post;
import tomasz.test.models.tag.Tag;
import tomasz.test.models.user.User;
import tomasz.test.observers.LogObserver;
import tomasz.test.services.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;


@Controller
@RequestMapping("/posts")
public class PostController extends BaseController {
    private final PostService postService;
    private final CategoryService categoryService;
    private final UserService userService;
    private final TagService tagService;
    private final TagUpdateService tagUpdateService;
    private final PostBackupService postBackupService;
    private final CommandInvoker commandInvoker;
    private final ContentManagementFacade contentFacade;
    private final PostRenderService postRenderService;
    private final Logger log;
    // List of observers for the LogSubject implementation
    private final List<LogObserver> observers = new ArrayList<>();

    public PostController(
            PostService postService,
            CategoryService categoryService,
            UserService userService,
            TagService tagService,
            TagUpdateService tagUpdateService,
            PostBackupService postBackupService,
            CommandInvoker commandInvoker,
            ContentManagementFacade contentFacade,
            PostRenderService postRenderService) {
        this.postService = postService;
        this.categoryService = categoryService;
        this.userService = userService;
        this.tagService = tagService;
        this.tagUpdateService = tagUpdateService;
        this.postBackupService = postBackupService;
        this.commandInvoker = commandInvoker;
        this.contentFacade = contentFacade;
        this.postRenderService = postRenderService;
        // usage L2 adapter
        this.log = new LoggerAdapter(tomasz.test.loggers.DatabaseLogger.getInstance());


        // Initialize observers
        this.observers.add(DatabaseLogger.getInstance());
    }

    /**
     * This is an implementation of the subscribe method from the LogSubject interface.
     * The purpose of this method is to add an observer to the list of observers that should be notified
     * when a significant event occurs in the system. The method first checks if the observer already exists
     * in the list to avoid duplicates, and only then proceeds to add the observer if it's not found.
     * This is particularly important for ensuring proper functioning of the Observer pattern and preventing
     * duplicate notifications being sent to the same observer instance.
     *
     * @param observer The LogObserver object that will be added to the list of observers.
     *                 This parameter cannot be null as it would cause NullPointerException when notifications are sent.
     */
    @Override
    public void subscribe(LogObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /**
     * Implementation of the unsubscribe method from the LogSubject interface.
     * This lengthy method is responsible for removing an observer from the list of observers.
     * When an observer is unsubscribed, it will no longer receive notifications from this subject.
     * This is an essential part of the Observer pattern implementation, allowing dynamic
     * registration and de-registration of observers during runtime. The operation is straightforward
     * and simply delegates to the ArrayList's remove method, which handles the actual removal of the observer
     * from the collection of registered observers. If the observer is not found in the list, the method does nothing.
     *
     * @param observer The LogObserver object that should be removed from the list of observers.
     */
    @Override
    public void unsubscribe(LogObserver observer) {
        observers.remove(observer);
    }

    /**
     * Implementation of the notifyObservers method from the LogSubject interface.
     * This extremely critical method serves as the core of the Observer pattern's notification mechanism.
     * It iterates through all registered observers and calls their update method with the provided message.
     * The method must be called whenever something significant happens that observers might be interested in.
     * The notification process is synchronous, meaning all observers will be notified in sequence,
     * which could potentially lead to performance issues if there are many observers or if the update
     * operations performed by observers are time-consuming. In a more sophisticated implementation,
     * asynchronous notification might be considered to prevent blocking. Also, this implementation
     * doesn't handle exceptions that might be thrown by observers during the update process.
     *
     * @param message The String message that will be passed to each observer. This message typically
     *                contains information about what event occurred. The message should be descriptive enough
     *                for observers to understand the context without additional information.
     */
    @Override
    public void notifyObservers(String message) {
        for (LogObserver observer : observers) {
            observer.update(message);
        }
    }

    @GetMapping
    public String doSomethingWithPostsAndCategories(@RequestParam(required = false) Long categoryId, Model model) {
        List<Post> posts;
        if (categoryId != null) {
            posts = postService.findByCategory(categoryId);
            model.addAttribute("selectedCategory", categoryId);
            // usage L6 Observer
            notifyObservers("Listing posts for category ID: " + categoryId);
        } else {
            // usage L3 Facade
            posts = contentFacade.getAllPosts();
            // usage L6 Observer
            notifyObservers("Listing all posts");
        }

        postRenderService.formatPostsForPreview(posts, 100);

        model.addAttribute("posts", posts);
        model.addAttribute("categories", categoryService.findAll());

        log.info("list posts");
        return "posts/post-list";
    }

    /**
     * This poorly named method that does way too many things at once and should be refactored.
     * It performs database operations, logging, and other side effects that make testing difficult.
     *
     * @param user         The user object that may not be necessary
     * @param post         The post to be processed
     * @param category     The category that might be irrelevant
     * @param tags         Tags collection that could be handled differently
     * @param isPublished  Boolean flag that indicates if post is published
     * @param isArchived   Boolean flag that is redundant with status
     * @param creationDate Date that should be set automatically
     * @param updateDate   Date that should be set automatically
     * @param viewCount    Integer that tracks views but doesn't belong here
     * @param likeCount    Integer tracking likes that should be calculated
     * @return A boolean indicating success or failure
     */
    private boolean handleSuperComplexPostOperation(User user, Post post, Long category, Set<Tag> tags,
                                                    boolean isPublished, boolean isArchived,
                                                    Date creationDate, Date updateDate,
                                                    int viewCount, int likeCount) {
        // This method is intentionally left empty as it's just for demonstration
        return true;
    }

    /**
     * This excessively complex utility method processes validation results in a highly inefficient way.
     * It contains unnecessarily complex logic and redundant parameters that make it hard to maintain.
     *
     * @param result      The binding result that could be handled more elegantly
     * @param user        The user that's not always needed here
     * @param post        The post that might be overkill to pass entirely
     * @param model       The Spring model that could be handled by the calling method
     * @param redirectUrl The URL string that should be determined elsewhere
     * @param errorMsg    The error message that could be standardized
     * @param timestamp   The timestamp that's irrelevant to validation
     * @param isAdmin     Boolean flag checking permissions that should be in a separate method
     * @param attempts    Integer counting validation attempts unnecessarily
     * @param maxRetries  Maximum number of retries that doesn't belong in validation
     * @return A boolean indicating if validation passed
     */
    private boolean checkValidationResultAndDoOtherStuff(BindingResult result, User user, Post post,
                                                         Model model, String redirectUrl, String errorMsg,
                                                         Long timestamp, boolean isAdmin, int attempts, int maxRetries) {
        // This method is intentionally left empty as it's just for demonstration
        return !result.hasErrors();
    }

    @GetMapping("/{id}")
    public String viewPost(@PathVariable Long id, Model model) {
        try {
            // usage L3 Facade
            Post post = contentFacade.getPostById(id)
                    .orElseThrow(PostException::notFound);

            String renderedContent = postRenderService.formatPostContent(post);

            Post displayPost = post.toBuilder()
                    .content(renderedContent)
                    .build();

            model.addAttribute("post", displayPost);
            model.addAttribute("postStatus", post.getStatus().toString());

            model.addAttribute("comments", post.getComments());
            model.addAttribute("tags", tagService.getTagsForPost(id));
            model.addAttribute("availableTags", tagService.getAllTags());

            // usage L6 Observer
            notifyObservers("User viewed post: " + post.getTitle() + " (ID: " + id + ")");

            return "posts/post-detail";
        } catch (CustomException e) {
            return handleError(model, e, "redirect:/posts");
        }
    }

    @GetMapping("/create")
    public String createPostForm(Model model) {
        model.addAttribute("post", new Post());
        model.addAttribute("categories", categoryService.findAll());
        // usage L3 Facade
        model.addAttribute("availableTags", contentFacade.getAllTags());
        log.info("post create form");
        return "posts/post-form";
    }

    @PostMapping("/create")
    public String createPost(
            @ModelAttribute("post") @Valid Post postData,
            @RequestParam(value = "tagNames", required = false) Set<String> tagNames,
            @RequestParam(value = "publish", required = false) String publish,
            BindingResult bindingResult,
            Authentication authentication,
            Model model) {
        try {
            if (bindingResult.hasErrors()) {
                // usage L6 Observer
                notifyObservers("Create post form validation failed for user: " + authentication.getName());
                model.addAttribute("categories", categoryService.findAll());
                model.addAttribute("availableTags", tagService.getAllTags());
                return "posts/post-form";
            }

            // usage L4 command
            boolean shouldPublish = "true".equals(publish);
            CreatePostCommand command = new CreatePostCommand(
                    shouldPublish,
                    postService,
                    userService,
                    tagService,
                    categoryService,
                    authentication,
                    model,
                    postData,
                    tagNames);

            commandInvoker.execute(command);
            // usage L6 Observer
            notifyObservers("Post created by user " + authentication.getName() + ": " + postData.getTitle());

            return "redirect:/posts";
        } catch (CustomException e) {
            return handleError(model, e, "posts/post-form");
        }
    }

    @GetMapping("/edit/{id}")
    public String editPostForm(@PathVariable Long id, Model model, Authentication authentication) {
        try {
            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(UserException::notFound);

            Post post = postService.findById(id)
                    .orElseThrow(PostException::notFound);

            if (!canEditPost(post, user)) {
                throw PostException.unauthorized();
            }

            model.addAttribute("post", post);
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("availableTags", tagService.getAllTags());
            model.addAttribute("postTags", tagService.getTagsForPost(id));
            return "posts/post-form";
        } catch (CustomException e) {
            return handleError(model, e, "redirect:/posts");
        }
    }

    @PostMapping("/{postId}/tags")
    public String updatePostTags(
            @PathVariable Long postId,
            @RequestParam(value = "tagIds", required = false) List<Long> tagIds) {
        Set<Tag> existingTags = tagService.getTagsForPost(postId);
        for (Tag tag : existingTags) {
            tagService.removeTagFromPost(postId, tag.getId());
        }

        if (tagIds != null) {
            for (Long tagId : tagIds) {
                tagService.addTagToPost(postId, tagId);
            }
        }

        return "redirect:/posts/" + postId;
    }

    @PostMapping("/edit/{id}")
    public String editPost(
            @PathVariable Long id,
            @ModelAttribute("post") @Valid Post updatedPostData,
            @RequestParam(value = "tagNames", required = false) Set<String> tagNames,
            BindingResult bindingResult,
            Authentication authentication,
            Model model) {
        try {
            if (bindingResult.hasErrors()) {
                // usage L6 Observer
                notifyObservers("Edit post form validation failed for user: " + authentication.getName() +
                        ", post ID: " + id);
                model.addAttribute("categories", categoryService.findAll());
                model.addAttribute("availableTags", tagService.getAllTags());
                return "posts/post-form";
            }

            Post existingPost = postService.findById(id)
                    .orElseThrow(PostException::notFound);

            // usage L4 command
            EditPostCommand command = new EditPostCommand(
                    postService,
                    userService,
                    tagService,
                    categoryService,
                    authentication,
                    model,
                    tagUpdateService,
                    id,
                    updatedPostData,
                    tagNames);

            commandInvoker.execute(command);
            // usage L6 Observer
            notifyObservers("Post edited by user " + authentication.getName() + ", post ID: " + id);

            return "redirect:/posts";
        } catch (CustomException e) {
            return handleError(model, e, "posts/post-form");
        }
    }

    // usage L1 prototype
    @GetMapping("/backup/{id}")
    public String backupPost(@PathVariable Long id, Model model, Authentication authentication) {
        try {
            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(UserException::notFound);

            Post post = postService.findById(id)
                    .orElseThrow(PostException::notFound);

            if (!canEditPost(post, user)) {
                throw PostException.unauthorized();
            }

            postBackupService.createBackup(post);
            // usage L6 Observer
            notifyObservers("Post backup created for post ID: " + id + " by user: " + authentication.getName());
            model.addAttribute("message", "Post backup created successfully");
            return "redirect:/posts/" + id;
        } catch (CustomException e) {
            return handleError(model, e, "redirect:/posts");
        }
    }

    @GetMapping("/restore/{id}")
    public String restorePost(@PathVariable Long id, Model model, Authentication authentication) {
        try {
            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(UserException::notFound);

            Post post = postService.findById(id)
                    .orElseThrow(PostException::notFound);

            if (!canEditPost(post, user)) {
                throw PostException.unauthorized();
            }

            boolean restored = postBackupService.restoreBackup(id, postService);

            if (restored) {
                // usage L6 Observer
                notifyObservers("Post restored from backup, post ID: " + id + " by user: " + authentication.getName());
                model.addAttribute("message", "Post restored from backup successfully");
            } else {
                // usage L6 Observer
                notifyObservers("No backup available for post ID: " + id);
                model.addAttribute("error", "No backup available for this post");
            }
            return "redirect:/posts/" + id;
        } catch (CustomException e) {
            return handleError(model, e, "redirect:/posts");
        }
    }

    // usage L1 prototype
    @GetMapping("/duplicate/{id}")
    public String duplicatePost(
            @PathVariable Long id,
            @RequestParam(value = "tagNames", required = false) Set<String> tagNames,
            Model model,
            Authentication authentication) {
        try {
            // usage L4 command
            DuplicatePostCommand command = new DuplicatePostCommand(
                    postService,
                    userService,
                    tagService,
                    categoryService,
                    tagUpdateService,
                    tagNames,
                    authentication,
                    model,
                    id);
            commandInvoker.execute(command);

            return "redirect:/posts/" + command.getResult().getId();
        } catch (CustomException e) {
            return handleError(model, e, "redirect:/posts");
        }
    }

    @DeleteMapping("/{id}")
    @ResponseBody
    public ResponseEntity<?> deletePost(@PathVariable Long id, Authentication authentication) {
        try {
            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(UserException::notFound);

            Post post = postService.findById(id)
                    .orElseThrow(PostException::notFound);

            if (!canEditPost(post, user)) {
                throw PostException.unauthorized();
            }

            postService.deleteById(id);
            // usage L6 Observer
            notifyObservers("Post deleted by user " + authentication.getName() + ", post ID: " + id);
            return ResponseEntity.ok().build();
        } catch (CustomException e) {
            // usage L6 Observer
            notifyObservers("Error deleting post ID: " + id + " by user " + authentication.getName() +
                    ": " + e.getMessage());
            return ResponseEntity.status(e.getStatus())
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/delete/{id}")
    public String deletePostGet(@PathVariable Long id, Authentication authentication, Model model) {
        try {
            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(UserException::notFound);

            Post post = postService.findById(id)
                    .orElseThrow(PostException::notFound);

            if (!canEditPost(post, user)) {
                throw PostException.unauthorized();
            }

            postService.deleteById(id);
            // usage L6 Observer
            notifyObservers("Post deleted via GET request by user " + authentication.getName() + ", post ID: " + id);
            return "redirect:/posts";
        } catch (CustomException e) {
            return handleError(model, e, "redirect:/posts");
        }
    }

    @PostMapping("/undo")
    public String undoLastCommand(Model model) {
        try {
            commandInvoker.undo();
            notifyObservers("Command undo operation performed successfully");
            model.addAttribute("message", "Last action undone successfully");
        } catch (CustomException e) {
            // usage L6 Observer
            notifyObservers("Command undo operation failed: " + e.getMessage());
            model.addAttribute("error", "Failed to undo: " + e.getMessage());
        }
        return "redirect:/posts";
    }

    @PostMapping("/redo")
    public String redoLastCommand(Model model) {
        try {
            commandInvoker.redo();
            // usage L6 Observer
            notifyObservers("Command redo operation performed successfully");
            model.addAttribute("message", "Action redone successfully");
        } catch (CustomException e) {
            // usage L6 Observer
            notifyObservers("Command redo operation failed: " + e.getMessage());
            model.addAttribute("error", "Failed to redo: " + e.getMessage());
        }
        return "redirect:/posts";
    }

    @GetMapping("/user/posts")
    public String getUsersPosts(
            @RequestParam(required = false) String statusName,
            Authentication authentication,
            Model model) {
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(UserException::notFound);

        List<Post> posts;
        if (statusName != null) {
            try {
                posts = postService.findByUserAndStatus(user, PostStatus.valueOf(statusName.toUpperCase()));
                model.addAttribute("selectedStatus", statusName);
            } catch (IllegalArgumentException e) {
                posts = contentFacade.getAllUserPosts(user);
                model.addAttribute("statusError", "Invalid status filter");
            }
        } else {
            // usage L3 Facade
            posts = contentFacade.getAllUserPosts(user);
        }

        postRenderService.formatPostsForPreview(posts, 100);

        model.addAttribute("posts", posts);
        model.addAttribute("statuses", PostStatus.getStatuses());

        log.info("list user posts");
        return "user/posts";
    }
}
