package tomasz.test.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import tomasz.test.exceptions.PostException;
import tomasz.test.models.Post;
import tomasz.test.models.User;
import tomasz.test.models.comments.Comment;
import tomasz.test.models.comments.CommentReply;
import tomasz.test.services.CommentService;
import tomasz.test.services.PostService;
import tomasz.test.services.UserService;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/posts/{postId}/comments")
public class CommentController {
    private final CommentService commentService;
    private final PostService postService;
    private final UserService userService;

    @GetMapping
    public String listComments(@PathVariable Long postId, Model model) {
        List<Comment> comments = commentService.findByPost(postId);
        model.addAttribute("comments", comments);
        Post post = postService.findById(postId)
                .orElseThrow(PostException::notFound);
        model.addAttribute("post", post);
        return "posts/post-detail";
    }

    @GetMapping("/{commentId}/replies")
    public String listReplies(@PathVariable Long postId, @PathVariable Long commentId, Model model) {
        Comment comment = commentService.findById(commentId);
        model.addAttribute("replies", comment.getReplies());
        model.addAttribute("commentId", commentId);
        Post post = postService.findById(postId)
                .orElseThrow(PostException::notFound);
        model.addAttribute("post", post);
        return "posts/post-detail";
    }

    @GetMapping("/add")
    public String addCommentForm(@PathVariable Long postId, Model model) {
        model.addAttribute("comment", new Comment());
        Post post = postService.findById(postId)
                .orElseThrow(PostException::notFound);
        model.addAttribute("post", post);
        return "posts/post-detail";
    }

    @PostMapping("/add")
    public String addComment(@PathVariable Long postId,
                             @ModelAttribute("comment") @Valid Comment comment,
                             BindingResult bindingResult,
                             Authentication authentication,
                             Model model) {
        if (bindingResult.hasErrors()) {
            Post post = postService.findById(postId)
                    .orElseThrow(PostException::notFound);
            model.addAttribute("post", post);
            return "posts/post-detail";
        }

        try {
            User currentUser = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            comment.setAuthor(currentUser);
            commentService.save(postId, comment);
            return "redirect:/posts/" + postId;
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            Post post = postService.findById(postId)
                    .orElseThrow(PostException::notFound);
            model.addAttribute("post", post);
            return "posts/post-detail";
        }
    }

    @GetMapping("/{commentId}/replies/add")
    public String addReplyForm(@PathVariable Long postId, @PathVariable Long commentId, Model model) {
        model.addAttribute("reply", new CommentReply());
        Post post = postService.findById(postId)
                .orElseThrow(PostException::notFound);
        model.addAttribute("post", post);
        model.addAttribute("commentId", commentId);
        return "comments/reply-form";
    }

    @PostMapping("/{commentId}/replies/add")
    public String addReply(@PathVariable Long postId,
                           @PathVariable Long commentId,
                           @ModelAttribute("reply") @Valid CommentReply reply,
                           BindingResult bindingResult,
                           Authentication authentication,
                           Model model) {
        if (bindingResult.hasErrors()) {
            Post post = postService.findById(postId)
                    .orElseThrow(PostException::notFound);
            model.addAttribute("post", post);
            model.addAttribute("commentId", commentId);
            return "comments/reply-form";
        }

        try {
            User currentUser = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            reply.setAuthor(currentUser);
            commentService.addReply(commentId, reply);
            return "redirect:/posts/" + postId;
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            Post post = postService.findById(postId)
                    .orElseThrow(PostException::notFound);
            model.addAttribute("post", post);
            model.addAttribute("commentId", commentId);
            return "comments/reply-form";
        }
    }

    @GetMapping("/{commentId}/edit")
    public String editCommentForm(@PathVariable Long postId, @PathVariable Long commentId, Model model) {
        Comment comment = commentService.findById(commentId);
        model.addAttribute("comment", comment);
        Post post = postService.findById(postId)
                .orElseThrow(PostException::notFound);
        model.addAttribute("post", post);
        return "redirect:/posts/" + postId;
    }

    @PostMapping("/{commentId}/edit")
    public String editComment(@PathVariable Long postId,
                              @PathVariable Long commentId,
                              @ModelAttribute("comment") @Valid Comment updatedCommentData,
                              BindingResult bindingResult,
                              Model model) {
        if (bindingResult.hasErrors()) {
            Post post = postService.findById(postId)
                    .orElseThrow(PostException::notFound);
            model.addAttribute("post", post);
            return "redirect:/posts/" + postId;
        }

        try {
            Comment existingComment = commentService.findById(commentId);
            existingComment.setContent(updatedCommentData.getContent());
            commentService.save(postId, existingComment);
            return "redirect:/posts/" + postId;
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            Post post = postService.findById(postId)
                    .orElseThrow(PostException::notFound);
            model.addAttribute("post", post);
            return "redirect:/posts/" + postId;
        }
    }

    @GetMapping("/{commentId}/replies/{replyId}/delete")
    public String deleteReply(@PathVariable Long postId,
                              @PathVariable Long commentId,
                              @PathVariable Long replyId,
                              Model model) {
        try {
            CommentReply replyToDelete = commentService.findReplyById(commentId, replyId);
            commentService.removeReply(commentId, replyToDelete);
            return "redirect:/posts/" + postId;
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "redirect:/posts/" + postId;
        }
    }

    @GetMapping("/{commentId}/delete")
    public String deleteComment(@PathVariable Long postId,
                                @PathVariable Long commentId,
                                Model model) {
        try {
            commentService.deleteById(commentId);
            return "redirect:/posts/" + postId;
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "redirect:/posts/" + postId;
        }
    }
}
