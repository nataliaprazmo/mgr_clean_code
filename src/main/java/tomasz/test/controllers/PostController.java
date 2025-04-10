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
import tomasz.test.loggers.Logger;
import tomasz.test.models.enums.PostStatus;
import tomasz.test.models.post.Post;
import tomasz.test.models.tag.Tag;
import tomasz.test.models.user.User;
import tomasz.test.services.*;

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
    }

    @GetMapping
    public String listPosts(@RequestParam(required = false) Long categoryId, Model model) {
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
