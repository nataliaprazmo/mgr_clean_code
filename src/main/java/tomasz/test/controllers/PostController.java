package tomasz.test.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.LoggerFactory;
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
import tomasz.test.decorators.DefaultPostContentFormatter;
import tomasz.test.decorators.MarkdownDecorator;
import tomasz.test.decorators.PostContentFormatter;
import tomasz.test.exceptions.CustomException;
import tomasz.test.exceptions.PostException;
import tomasz.test.exceptions.UserException;
import tomasz.test.facade.ContentManagementFacade;
import tomasz.test.loggers.DatabaseLogger;
import tomasz.test.loggers.Logger;
import tomasz.test.mediator.NotificationMediator;
import tomasz.test.models.Like;
import tomasz.test.models.comments.CommentComponent;
import tomasz.test.models.post.Post;
import tomasz.test.models.post.PostStatus;
import tomasz.test.models.tags.Tag;
import tomasz.test.models.user.User;
import tomasz.test.observers.LogObserver;
import tomasz.test.observers.LogSubject;
import tomasz.test.renderers.ContentRenderer;
import tomasz.test.renderers.PostRenderer;
import tomasz.test.renderers.SanitizedHtmlRenderer;
import tomasz.test.services.*;
import tomasz.test.visitor.DisplayVisitor;
import tomasz.test.visitor.StatisticsVisitor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Controller
@RequestMapping("/posts")
public class PostController implements LogSubject {
    private final PostService postService;
    private final CategoryService categoryService;
    private final UserService userService;
    private final LikeService likeService;
    private final TagUpdateService tagUpdateService;
    private final CommentService commentService;
    // usage L4 mediator
    private final NotificationMediator notificationMediator;
    // usage L2 adapter
    Logger log = new LoggerAdapter(DatabaseLogger.getInstance());
    // needed for L1 prototype
    private final PostBackupService postBackupService;
    private final TagService tagService;
    // usage L4 command
    private final CommandInvoker commandInvoker;
    // usage L3 Facade 1
    private final ContentManagementFacade contentFacade;
    // usage L4 Memento 1
    private final PostHistoryService postHistoryService;
    
    // List of observers for the LogSubject implementation
    private final List<LogObserver> observers = new ArrayList<>();
    
    // Constructor replacing @RequiredArgsConstructor
    public PostController(PostService postService, 
                      CategoryService categoryService,
                      UserService userService,
                      LikeService likeService,
                      TagUpdateService tagUpdateService,
                      CommentService commentService,
                      NotificationMediator notificationMediator,
                      PostBackupService postBackupService,
                      TagService tagService,
                      CommandInvoker commandInvoker,
                      ContentManagementFacade contentFacade,
                      PostHistoryService postHistoryService) {
        this.postService = postService;
        this.categoryService = categoryService;
        this.userService = userService;
        this.likeService = likeService;
        this.tagUpdateService = tagUpdateService;
        this.commentService = commentService;
        this.notificationMediator = notificationMediator;
        this.postBackupService = postBackupService;
        this.tagService = tagService;
        this.commandInvoker = commandInvoker;
        this.contentFacade = contentFacade;
        this.postHistoryService = postHistoryService;
        
        // Initialize observers
        this.observers.add(DatabaseLogger.getInstance());
    }

    // LogSubject interface implementation
    @Override
    public void subscribe(LogObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void unsubscribe(LogObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(String message) {
        for (LogObserver observer : observers) {
            observer.update(message);
        }
    }

    @GetMapping
    public String listPosts(@RequestParam(required = false) Long categoryId, Model model) {
        List<Post> posts;
        if (categoryId != null) {
            posts = postService.findByCategory(categoryId);
            model.addAttribute("selectedCategory", categoryId);
            // usage L6 observer
            notifyObservers("Listing posts for category ID: " + categoryId);
        } else {
            // usage L3 Facade 2
            posts = contentFacade.getAllPosts();
            // usage L6 observer
            notifyObservers("Listing all posts");
        }

        // usage L2 Bridge 1
        // Użycie wzorca Bridge do renderowania podglądów postów na liście
        // PostRenderer (abstrakcja) + SanitizedHtmlRenderer (implementacja) - zapobiega
        // atakom XSS
        PostRenderer renderer = new PostRenderer(new SanitizedHtmlRenderer());
        posts.forEach(post -> {
            String preview = renderer.renderExcerpt(post.getContent(), 100);
            post.setContent(preview);
        });

        model.addAttribute("posts", posts);
        model.addAttribute("categories", categoryService.findAll());

        log.info("list posts");
        return "posts/post-list";
    }

    @GetMapping("/{id}")
    public String viewPost(@PathVariable Long id, Model model) {
        try {
            // usage L3 Facade 4
            Post post = contentFacade.getPostById(id)
                    .orElseThrow(PostException::notFound);

            // usage L2 Decorator 1
            // Zastosuj formatowanie markdown do treści postu podczas wyświetlania
            PostContentFormatter markdownFormatter = new MarkdownDecorator(new DefaultPostContentFormatter());
            String formattedContent = markdownFormatter.format(post.getContent());

            // usage L2 Bridge 2
            // Użyj wzorca Bridge do renderowania sformatowanej treści z sanityzacją HTML
            ContentRenderer renderer = new PostRenderer(new SanitizedHtmlRenderer());
            String renderedContent = renderer.render(formattedContent);

            Post displayPost = post.toBuilder()
                    .content(renderedContent)
                    .build();

            model.addAttribute("post", displayPost);
            model.addAttribute("postStatus", post.getStatus().toString());

            // L2 composite comments fetch
            List<CommentComponent> comments = post.getComments();
            if (!comments.isEmpty()) {
                // model.addAttribute("comments", comments);
                // usage L5 visitor
                StatisticsVisitor statsVisitor = new StatisticsVisitor();
                commentService.acceptVisitorForPost(post.getId(), statsVisitor);
                List<String> commentDisplays = new ArrayList<>();
                DisplayVisitor displayVisitor = new DisplayVisitor();
                commentService.acceptVisitorForPost(post.getId(), displayVisitor);

                model.addAttribute("comments", comments);
                model.addAttribute("commentDisplays", displayVisitor.getHtmlOutput());
                model.addAttribute("stats", statsVisitor);
            }
            model.addAttribute("tags", tagService.getTagsForPost(id));
            model.addAttribute("availableTags", tagService.getAllTags());
            // usage L1 Singleton
            DatabaseLogger.getInstance().info("showing post: " + post);
            
            // usage L6 observer
            notifyObservers("User viewed post: " + post.getTitle() + " (ID: " + id + ")");
            
            return "posts/post-detail";
        } catch (CustomException e) {
            // usage L6 observer
            notifyObservers("Error viewing post with ID " + id + ": " + e.getMessage());
            model.addAttribute("error", e.getMessage());
            return "redirect:/posts";
        }
    }

    @GetMapping("/create")
    public String createPostForm(Model model) {
        model.addAttribute("post", new Post());
        model.addAttribute("categories", categoryService.findAll());
        // usage L3 Facade 5
        model.addAttribute("availableTags", contentFacade.getAllTags());
        // usage L1 Singleton
        DatabaseLogger.getInstance().info("post create form");
        return "posts/post-form";
    }

    // usage L1 builder
    @PostMapping("/create")
    public String createPost(@ModelAttribute("post") @Valid Post postData,
                             @RequestParam(value = "tagNames", required = false) Set<String> tagNames,
                             @RequestParam(value = "publish", required = false) String publish,
                             BindingResult bindingResult,
                             Authentication authentication,
                             Model model) {
        try {
            if (bindingResult.hasErrors()) {
                // usage L6 observer
                notifyObservers("Create post form validation failed for user: " + authentication.getName());
                model.addAttribute("categories", categoryService.findAll());
                model.addAttribute("availableTags", tagService.getAllTags());
                return "posts/post-form";
            }
            //
            // // Get the current user
            // User currentUser = userService.findByUsername(authentication.getName())
            // .orElseThrow(UserException::notFound);
            //
            // // usage L2 Decorator 2
            // // Zastosuj dekorator emoji do tytułu i treści postu podczas tworzenia
            // PostContentFormatter emojiFormatter = new EmojiDecorator(new
            // DefaultPostContentFormatter());
            // String formattedTitle = emojiFormatter.format(postData.getTitle());
            // String formattedContent = emojiFormatter.format(postData.getContent());
            //
            // // usage L2 Bridge 3
            // // Użyj wzorca Bridge do sanityzacji treści przed zapisem do bazy danych
            // ContentRenderer sanitizer = new PostRenderer(new SanitizedHtmlRenderer());
            // String sanitizedContent = sanitizer.render(formattedContent);
            //
            // // Use the builder to create a validated post with formatted content
            // Post post = Post.customBuilder()
            // .title(formattedTitle)
            // .content(sanitizedContent)
            // .category(postData.getCategory())
            // .author(currentUser)
            // .build();
            //
            // postService.save(post);
            // // usage L3 flyweight
            // if (tagNames != null && !tagNames.isEmpty()) {
            // postService.addTagsToPost(post.getId(), tagNames);
            // Hibernate.initialize(post.getTags());
            // }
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
            
            // usage L6 observer
            notifyObservers("Post created by user " + authentication.getName() + ": " + postData.getTitle());

            return "redirect:/posts";
        } catch (CustomException e) {
            // usage L6 observer
            notifyObservers("Error creating post by user " + authentication.getName() + ": " + e.getMessage());
            model.addAttribute("error", e.getMessage());
            model.addAttribute("categories", categoryService.findAll());
            return "posts/post-form";
        }
    }

    @GetMapping("/edit/{id}")
    public String editPostForm(@PathVariable Long id, Model model, Authentication authentication) {
        try {
            Post post = postService.findById(id)
                    .orElseThrow(PostException::notFound);

            if (!canEditPost(post, authentication)) {
                throw PostException.unauthorized();
            }

            model.addAttribute("post", post);
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("availableTags", tagService.getAllTags());
            model.addAttribute("postTags", tagService.getTagsForPost(id));
            return "posts/post-form";
        } catch (CustomException e) {
            model.addAttribute("error", e.getMessage());
            return "redirect:/posts";
        }
    }

    // usage L2 composite
    @PostMapping("/{postId}/tags")
    public String updatePostTags(@PathVariable Long postId,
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

    // usage L1 builder
    // usage L4 Memento 2
    @PostMapping("/edit/{id}")
    public String editPost(@PathVariable Long id,
                           @ModelAttribute("post") @Valid Post updatedPostData,
                           @RequestParam(value = "tagNames", required = false) Set<String> tagNames,
                           BindingResult bindingResult,
                           Authentication authentication,
                           Model model) {
        try {
            if (bindingResult.hasErrors()) {
                // usage L6 observer
                notifyObservers("Edit post form validation failed for user: " + authentication.getName() + ", post ID: " + id);
                model.addAttribute("categories", categoryService.findAll());
                model.addAttribute("availableTags", tagService.getAllTags());
                return "posts/post-form";
            }
            // Post existingPost = postService.findById(id)
            // .orElseThrow(PostException::notFound);
            //
            // if (!canEditPost(existingPost, authentication)) {
            // throw PostException.unauthorized();
            // }
            //
            // // usage L2 Decorator 3
            // // Zastosuj dekorator emoji do tytułu i treści postu podczas edycji
            // // Zapewnia spójne działanie z funkcją tworzenia postów
            // PostContentFormatter emojiFormatter = new EmojiDecorator(new
            // DefaultPostContentFormatter());
            // String formattedTitle = emojiFormatter.format(updatedPostData.getTitle());
            // String formattedContent =
            // emojiFormatter.format(updatedPostData.getContent());
            //
            // Post updatedPost = existingPost.toBuilder()
            // .title(formattedTitle)
            // .content(formattedContent)
            // .category(updatedPostData.getCategory())
            // .build();
            //
            // postService.save(updatedPost);
            // // usage L3 flyweight
            // tagUpdateService.handleTagsUpdate(id, tagNames);

            Post existingPost = postService.findById(id)
                    .orElseThrow(PostException::notFound);

            // Zapisz stan posta przed zmianami
            postHistoryService.saveState(existingPost, authentication.getName());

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
            
            // usage L6 observer
            notifyObservers("Post edited by user " + authentication.getName() + ", post ID: " + id);

            return "redirect:/posts";
        } catch (CustomException e) {
            // usage L6 observer
            notifyObservers("Error editing post by user " + authentication.getName() + ", post ID: " + id + ": " + e.getMessage());
            model.addAttribute("error", e.getMessage());
            model.addAttribute("categories", categoryService.findAll());
            return "posts/post-form";
        }
    }

    private boolean canEditPost(Post post, Authentication authentication) {
        if (authentication == null)
            return false;

        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(UserException::notFound);

        return user.getRoles().contains("ROLE_ADMIN") ||
                post.getAuthor().getId().equals(user.getId());
    }

    // usage L1 prototype
    @GetMapping("/backup/{id}")
    public String backupPost(@PathVariable Long id, Model model, Authentication authentication) {
        try {
            Post post = postService.findById(id)
                    .orElseThrow(PostException::notFound);

            if (!canEditPost(post, authentication)) {
                throw PostException.unauthorized();
            }

            postBackupService.createBackup(post);
            // usage L6 observer
            notifyObservers("Post backup created for post ID: " + id + " by user: " + authentication.getName());
            model.addAttribute("message", "Post backup created successfully");
            return "redirect:/posts/" + id;
        } catch (CustomException e) {
            // usage L6 observer
            notifyObservers("Error creating backup for post ID: " + id + ": " + e.getMessage());
            model.addAttribute("error", e.getMessage());
            return "redirect:/posts";
        }
    }

    @GetMapping("/restore/{id}")
    public String restorePost(@PathVariable Long id, Model model, Authentication authentication) {
        try {
            Post post = postService.findById(id)
                    .orElseThrow(PostException::notFound);

            if (!canEditPost(post, authentication)) {
                throw PostException.unauthorized();
            }

            boolean restored = postBackupService.restoreBackup(id, postService);

            if (restored) {
                // usage L6 observer
                notifyObservers("Post restored from backup, post ID: " + id + " by user: " + authentication.getName());
                model.addAttribute("message", "Post restored from backup successfully");
            } else {
                // usage L6 observer
                notifyObservers("No backup available for post ID: " + id);
                model.addAttribute("error", "No backup available for this post");
            }
            return "redirect:/posts/" + id;
        } catch (CustomException e) {
            // usage L6 observer
            notifyObservers("Error restoring post from backup, post ID: " + id + ": " + e.getMessage());
            model.addAttribute("error", e.getMessage());
            return "redirect:/posts";
        }
    }

    // usage L1 prototype
    @GetMapping("/duplicate/{id}")
    public String duplicatePost(@PathVariable Long id,
                                @RequestParam(value = "tagNames", required = false) Set<String> tagNames,
                                Model model,
                                Authentication authentication) {
        try {
            // Post originalPost = postService.findById(id)
            // .orElseThrow(PostException::notFound);
            //
            // if (!canEditPost(originalPost, authentication)) {
            // throw PostException.unauthorized();
            // }
            //
            // // usage L2 Decorator 3
            // // Wzbogać treść postu przed duplikacją, dodając informację o źródle
            // PostContentFormatter attributionDecorator = new BasePostContentDecorator(
            // new DefaultPostContentFormatter()) {
            // @Override
            // public String format(String content) {
            // String formattedContent = super.format(content);
            // return formattedContent + "\n\n---\n*Ten post jest duplikatem oryginalnego
            // postu " +
            // "utworzonego przez " + originalPost.getAuthor().getUsername() +
            // " w dniu " + originalPost.getCreatedAt() + ".*";
            // }
            // };
            //
            // // Stosowanie dekoratora do treści przed klonowaniem
            // String attributedContent =
            // attributionDecorator.format(originalPost.getContent());
            //
            // // Najpierw klonuj, potem modyfikuj treść
            // Post duplicatedPost = originalPost.clone();
            // duplicatedPost.setTitle("Copy of " + duplicatedPost.getTitle());
            // duplicatedPost.setContent(attributedContent);
            //
            // postService.save(duplicatedPost);
            //
            // // usage L3 flyweight
            // Set<String> tagsToApply = tagNames;
            // if (tagsToApply == null || tagsToApply.isEmpty()) {
            // tagsToApply = originalPost.getTags().stream()
            // .map(Tag::getName)
            // .collect(Collectors.toSet());
            // }
            // tagUpdateService.handleTagsUpdate(duplicatedPost.getId(), tagsToApply);
            //
            // model.addAttribute("message", "Post duplicated successfully");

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
            model.addAttribute("error", e.getMessage());
            return "redirect:/posts";
        }
    }

    // usage L1 builder
    // method to create a draft post
    // moved to create post command
//    @PostMapping("/create-draft")
//    public String createDraftPost(@ModelAttribute("post") Post postData,
//                                  Authentication authentication,
//                                  Model model) {
//        try {
//            User currentUser = userService.findByUsername(authentication.getName())
//                    .orElseThrow(UserException::notFound);
//
//            // buildDraft method for draft posts
//            Post draftPost = Post.customBuilder()
//                    .title(postData.getTitle())
//                    .content(postData.getContent())
//                    .category(postData.getCategory())
//                    .author(currentUser)
//                    .buildDraft();
//
//            postService.save(draftPost);
//            return "redirect:/posts";
//        } catch (CustomException e) {
//            model.addAttribute("error", e.getMessage());
//            model.addAttribute("categories", categoryService.findAll());
//            return "posts/post-form";
//        }
//    }

    @DeleteMapping("/{id}")
    @ResponseBody
    public ResponseEntity<?> deletePost(@PathVariable Long id, Authentication authentication) {
        try {
            Post post = postService.findById(id)
                    .orElseThrow(PostException::notFound);

            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(UserException::notFound);

            if (!post.getAuthor().equals(user) &&
                    !user.getRoles().contains("ROLE_ADMIN")) {
                throw PostException.unauthorized();
            }

            postService.deleteById(id);
            // usage L6 observer
            notifyObservers("Post deleted by user " + authentication.getName() + ", post ID: " + id);
            return ResponseEntity.ok().build();
        } catch (CustomException e) {
            // usage L6 observer
            notifyObservers("Error deleting post ID: " + id + " by user " + authentication.getName() + ": " + e.getMessage());
            return ResponseEntity.status(e.getStatus())
                    .body(Map.of("error", e.getMessage()));
        }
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

    // usage L1 builder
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
            // usage L4 mediator
            notificationMediator.notifyPostLiked(post, like, user);
            
            // Add logging via observer pattern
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

    @GetMapping("/delete/{id}")
    public String deletePostGet(@PathVariable Long id, Authentication authentication, Model model) {
        try {
            Post post = postService.findById(id)
                    .orElseThrow(PostException::notFound);

            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(UserException::notFound);

            if (!post.getAuthor().equals(user) &&
                    !user.getRoles().contains("ROLE_ADMIN")) {
                throw PostException.unauthorized();
            }

            postService.deleteById(id);
            // usage L6 observer
            notifyObservers("Post deleted via GET request by user " + authentication.getName() + ", post ID: " + id);
            return "redirect:/posts";
        } catch (CustomException e) {
            // usage L6 observer
            notifyObservers("Error deleting post via GET, post ID: " + id + ": " + e.getMessage());
            model.addAttribute("error", e.getMessage());
            return "redirect:/posts";
        }
    }

    // usage L4 command
    @PostMapping("/undo")
    public String undoLastCommand(Model model) {
        try {
            commandInvoker.undo();
            // usage L6 observer
            notifyObservers("Command undo operation performed successfully");
            model.addAttribute("message", "Last action undone successfully");
        } catch (CustomException e) {
            // usage L6 observer
            notifyObservers("Command undo operation failed: " + e.getMessage());
            model.addAttribute("error", "Failed to undo: " + e.getMessage());
        }
        return "redirect:/posts";
    }

    // usage L4 command
    @PostMapping("/redo")
    public String redoLastCommand(Model model) {
        try {
            commandInvoker.redo();
            // usage L6 observer
            notifyObservers("Command redo operation performed successfully");
            model.addAttribute("message", "Action redone successfully");
        } catch (CustomException e) {
            // usage L6 observer
            notifyObservers("Command redo operation failed: " + e.getMessage());
            model.addAttribute("error", "Failed to redo: " + e.getMessage());
        }
        return "redirect:/posts";
    }

    // helper function for usage L3 flyweight
    // extracted to service
    // private void handleTagsUpdate(Long postId, Set<String> tagNames) {
    // if (tagNames != null && !tagNames.isEmpty()) {
    // Set<Tag> existingTags = tagService.getTagsForPost(postId);
    // System.out.println("TagNames: " + tagNames);
    //
    // Set<String> existingTagNames = existingTags.stream()
    // .map(Tag::getName)
    // .collect(Collectors.toSet());
    //
    // Set<Long> tagsToRemove = existingTags.stream()
    // .filter(tag -> !tagNames.contains(tag.getName()))
    // .map(Tag::getId)
    // .collect(Collectors.toSet());
    //
    // for (Long tagId : tagsToRemove) {
    // tagService.removeTagFromPost(postId, tagId);
    // }
    //
    // Set<String> tagsToAdd = tagNames.stream()
    // .filter(tag -> !existingTagNames.contains(tag))
    // .collect(Collectors.toSet());
    //
    // if (!tagsToAdd.isEmpty()) {
    // postService.addTagsToPost(postId, tagsToAdd);
    // }
    // }
    // }

    // usage L4 Memento 3
    @GetMapping("/{id}/history")
    public String viewPostHistory(@PathVariable Long id, Model model, Authentication authentication) {
        try {
            Post post = postService.findById(id)
                    .orElseThrow(PostException::notFound);

            if (!canEditPost(post, authentication)) {
                throw PostException.unauthorized();
            }

            model.addAttribute("post", post);
            model.addAttribute("postHistory", postHistoryService.getHistory(id));
            
            // usage L6 observer
            notifyObservers("Post history viewed for post ID: " + id + " by user: " + authentication.getName());
            return "posts/post-history";
        } catch (CustomException e) {
            // usage L6 observer
            notifyObservers("Error viewing post history for post ID: " + id + ": " + e.getMessage());
            model.addAttribute("error", e.getMessage());
            return "redirect:/posts";
        }
    }

    // usage L4 Memento 4
    @PostMapping("/{id}/restore/{versionIndex}")
    public String restorePostVersion(@PathVariable Long id,
                                     @PathVariable int versionIndex,
                                     Authentication authentication,
                                     Model model) {
        try {
            Post post = postService.findById(id)
                    .orElseThrow(PostException::notFound);

            if (!canEditPost(post, authentication)) {
                throw PostException.unauthorized();
            }

            boolean restored = postHistoryService.restoreState(post, versionIndex);

            if (restored) {
                // usage L6 observer
                notifyObservers("Post restored to version " + versionIndex + " for post ID: " + id + " by user: " + authentication.getName());
                model.addAttribute("message", "Post restored to previous version successfully");
            } else {
                // usage L6 observer
                notifyObservers("Failed to restore post to version " + versionIndex + " for post ID: " + id);
                model.addAttribute("error", "Failed to restore post to requested version");
            }
            return "redirect:/posts/" + id;
        } catch (CustomException e) {
            // usage L6 observer
            notifyObservers("Error restoring post version for post ID: " + id + ": " + e.getMessage());
            model.addAttribute("error", e.getMessage());
            return "redirect:/posts";
        }
    }

    // usage L5 state
    // publish
    @PostMapping("/{id}/publish")
    public String publishPost(@PathVariable Long id, Authentication authentication, Model model) {
        try {
            Post post = postService.findById(id)
                    .orElseThrow(PostException::notFound);

            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(UserException::notFound);

            post = post.publish(user);
            postService.save(post);

            return "redirect:/posts/" + id;
        } catch (CustomException e) {
            model.addAttribute("error", e.getMessage());
            return "redirect:/user/posts";
        }
    }

    // archieve
    @PostMapping("/{id}/archive")
    public String archivePost(@PathVariable Long id, Authentication authentication, Model model) {
        try {
            Post post = postService.findById(id)
                    .orElseThrow(PostException::notFound);

            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(UserException::notFound);

            post = post.archive(user);
            postService.save(post);

            return "redirect:/posts/" + id;
        } catch (CustomException e) {
            model.addAttribute("error", e.getMessage());
            return "redirect:/user/posts";
        }
    }

    // draft / unpublish
    @PostMapping("/{id}/draft")
    public String draftPost(@PathVariable Long id, Authentication authentication, Model model) {
        try {
            Post post = postService.findById(id)
                    .orElseThrow(PostException::notFound);

            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(UserException::notFound);

            post = post.draft(user);
            postService.save(post);

            return "redirect:/posts/" + id;
        } catch (CustomException e) {
            model.addAttribute("error", e.getMessage());
            return "redirect:/user/posts";
        }
    }

    // needed for L5 state
    @GetMapping("/user/posts")
    public String getUsersPosts(@RequestParam(required = false) String statusName, Authentication authentication, Model model) {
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
            // usage L3 Facade 2
            posts = contentFacade.getAllUserPosts(user);
        }

        // usage L2 Bridge 1
        PostRenderer renderer = new PostRenderer(new SanitizedHtmlRenderer());
        posts.forEach(post -> {
            String preview = renderer.renderExcerpt(post.getContent(), 100);
            post.setContent(preview);
        });

        model.addAttribute("posts", posts);
        model.addAttribute("statuses", PostStatus.getStatuses());

        log.info("list posts");
        return "user/posts";
    }
}
