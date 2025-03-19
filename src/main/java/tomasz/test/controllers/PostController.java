package tomasz.test.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import tomasz.test.exceptions.CustomException;
import tomasz.test.exceptions.PostException;
import tomasz.test.exceptions.UserException;
import tomasz.test.loggers.DatabaseLogger;
import tomasz.test.models.Like;
import tomasz.test.models.Post;
import tomasz.test.models.User;
import tomasz.test.models.comments.CommentComponent;
import tomasz.test.models.tags.Tag;
import tomasz.test.services.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Controller
@RequiredArgsConstructor
@RequestMapping("/posts")
public class PostController {
    private final PostService postService;
    private final CategoryService categoryService;
    private final UserService userService;
    private final LikeService likeService;
    //    needed for L1 prototype
    private final PostBackupService postBackupService;
    private final TagService tagService;

    @GetMapping
    public String listPosts(@RequestParam(required = false) Long categoryId, Model model) {
        if (categoryId != null) {
            model.addAttribute("posts", postService.findByCategory(categoryId));
            model.addAttribute("selectedCategory", categoryId);
        } else {
            model.addAttribute("posts", postService.findAll());
        }
        model.addAttribute("categories", categoryService.findAll());
        //usage L1 Singleton
        DatabaseLogger.getInstance().info("posts list");
        return "posts/post-list";
    }

    @GetMapping("/{id}")
    public String viewPost(@PathVariable Long id, Model model) {
        try {
            Post post = postService.findById(id)
                    .orElseThrow(PostException::notFound);
            model.addAttribute("post", post);
            // L2 composite comments fetch
            List<CommentComponent> comments = post.getComments();
            if (!comments.isEmpty()) {
                model.addAttribute("comments", comments);
            }
            if (!tagService.getTagsForPost(id).isEmpty()) {
                model.addAttribute("tags", tagService.getTagsForPost(id));
            }
            model.addAttribute("availableTags", tagService.getAllTags());
            //usage L1 Singleton
            DatabaseLogger.getInstance().info("showing post: " + post);
            return "posts/post-detail";
        } catch (CustomException e) {
            model.addAttribute("error", e.getMessage());
            return "redirect:/posts";
        }
    }

    @GetMapping("/create")
    public String createPostForm(Model model) {
        model.addAttribute("post", new Post());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("availableTags", tagService.getAllTags());
        //usage L1 Singleton
        DatabaseLogger.getInstance().info("post create form");
        return "posts/post-form";
    }

    // usage L1 builder
    @PostMapping("/create")
    public String createPost(@ModelAttribute("post") @Valid Post postData,
                             BindingResult bindingResult,
                             Authentication authentication,
                             Model model) {
        try {
            if (bindingResult.hasErrors()) {
                model.addAttribute("categories", categoryService.findAll());
                return "posts/post-form";
            }

//            old code + in params changed name from post to postData
//            if (postData.getContent().trim().isEmpty()) {
//                throw PostException.emptyContent();
//            }
//
//            String username = authentication.getName();
//            userService.findByUsername(username)
//                    .ifPresent(post::setAuthor);
            // Get the current user
            User currentUser = userService.findByUsername(authentication.getName())
                    .orElseThrow(UserException::notFound);

            // Use the builder to create a validated post
            Post post = Post.customBuilder()
                    .title(postData.getTitle())
                    .content(postData.getContent())
                    .category(postData.getCategory())
                    .author(currentUser)
                    .build();

            postService.save(post);
            return "redirect:/posts";
        } catch (CustomException e) {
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
            if (!tagService.getTagsForPost(id).isEmpty()) {
                model.addAttribute("postTags", tagService.getTagsForPost(id));
            }
            return "posts/post-form";
        } catch (CustomException e) {
            model.addAttribute("error", e.getMessage());
            return "redirect:/posts";
        }
    }

    //    usage L2 composite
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
    @PostMapping("/edit/{id}")
    public String editPost(@PathVariable Long id,
                           @ModelAttribute("post") @Valid Post updatedPostData,
                           BindingResult bindingResult,
                           Authentication authentication,
                           Model model) {
        try {
            if (bindingResult.hasErrors()) {
                model.addAttribute("categories", categoryService.findAll());
                return "posts/post-form";
            }

            Post existingPost = postService.findById(id)
                    .orElseThrow(PostException::notFound);

            if (!canEditPost(existingPost, authentication)) {
                throw PostException.unauthorized();
            }

//            existingPost.setTitle(updatedPost.getTitle());
//            existingPost.setContent(updatedPost.getContent());
//            existingPost.setCategory(updatedPost.getCategory());

            Post updatedPost = existingPost.toBuilder()
                    .title(updatedPostData.getTitle())
                    .content(updatedPostData.getContent())
                    .category(updatedPostData.getCategory())
                    .build();

//            postService.save(existingPost);
            postService.save(updatedPost);
            return "redirect:/posts";
        } catch (CustomException e) {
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


    //    usage L1 prototype
    @GetMapping("/backup/{id}")
    public String backupPost(@PathVariable Long id, Model model, Authentication authentication) {
        try {
            Post post = postService.findById(id)
                    .orElseThrow(PostException::notFound);

            if (!canEditPost(post, authentication)) {
                throw PostException.unauthorized();
            }

            postBackupService.createBackup(post);
            model.addAttribute("message", "Post backup created successfully");
            return "redirect:/posts/" + id;
        } catch (CustomException e) {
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
                model.addAttribute("message", "Post restored from backup successfully");
            } else {
                model.addAttribute("error", "No backup available for this post");
            }
            return "redirect:/posts/" + id;
        } catch (CustomException e) {
            model.addAttribute("error", e.getMessage());
            return "redirect:/posts";
        }
    }

    //    usage L1 prototype
    @GetMapping("/duplicate/{id}")
    public String duplicatePost(@PathVariable Long id, Model model, Authentication authentication) {
        try {
            Post originalPost = postService.findById(id)
                    .orElseThrow(PostException::notFound);

            if (!canEditPost(originalPost, authentication)) {
                throw PostException.unauthorized();
            }

            Post duplicatedPost = originalPost.clone();
            duplicatedPost.setTitle("Copy of " + duplicatedPost.getTitle());

            postService.save(duplicatedPost);
            model.addAttribute("message", "Post duplicated successfully");
            return "redirect:/posts/" + duplicatedPost.getId();
        } catch (CustomException e) {
            model.addAttribute("error", e.getMessage());
            return "redirect:/posts";
        }
    }

    // usage L1 builder
    // method to create a draft post
    @PostMapping("/create-draft")
    public String createDraftPost(@ModelAttribute("post") Post postData,
                                  Authentication authentication,
                                  Model model) {
        try {
            User currentUser = userService.findByUsername(authentication.getName())
                    .orElseThrow(UserException::notFound);

            // buildDraft method for draft posts
            Post draftPost = Post.customBuilder()
                    .title(postData.getTitle())
                    .content(postData.getContent())
                    .category(postData.getCategory())
                    .author(currentUser)
                    .buildDraft();

            postService.save(draftPost);
            return "redirect:/posts";
        } catch (CustomException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("categories", categoryService.findAll());
            return "posts/post-form";
        }
    }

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
            return ResponseEntity.ok().build();
        } catch (CustomException e) {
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

//            likeService.toggleLike(postId, user.getId(), isLike);
            Post post = postService.findById(postId)
                    .orElseThrow(PostException::notFound);

            Like like = Like.customLikeBuilder()
                    .post(post)
                    .user(user)
                    .isLike(isLike)
                    .build();
            likeService.toggleLike(like);

            return ResponseEntity.ok().body(Map.of(
                    "likes", post.getLikesCount(),
                    "dislikes", post.getDislikesCount()));
        } catch (CustomException e) {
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
            return "redirect:/posts";
        } catch (CustomException e) {
            model.addAttribute("error", e.getMessage());
            return "redirect:/posts";
        }
    }
}
