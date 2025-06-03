package tomasz.test.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import tomasz.test.exceptions.PostException;
import tomasz.test.facade.ContentManagementFacade;
import tomasz.test.mediator.NotificationMediator;
import tomasz.test.models.Notification;
import tomasz.test.models.comment.Comment;
import tomasz.test.models.comment.CommentComponent;
import tomasz.test.models.comment.CommentEditDTO;
import tomasz.test.models.comment.CommentReply;
import tomasz.test.models.enums.NotificationEvent;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;
import tomasz.test.observers.PostObserver;
import tomasz.test.observers.PostSubject;
import tomasz.test.services.CommentService;
import tomasz.test.services.NotificationService;
import tomasz.test.services.PostService;
import tomasz.test.services.UserService;
import tomasz.test.visitor.DisplayVisitor;
import tomasz.test.visitor.EditVisitor;
import tomasz.test.visitor.StatisticsVisitor;
import tomasz.test.services.CommentFormatterService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/posts/{postId}/comments")
public class CommentController {
    private final CommentService commentService;
    private final PostService postService;
    private final UserService userService;
    // usage L4 mediator
    private final NotificationMediator notificationMediator;
    // usage L3 Facade 3
    private final ContentManagementFacade contentFacade;
    private final NotificationService notificationService;
    private final CommentFormatterService commentFormatter; // Changed from CommentFormatter

    @ModelAttribute("post")
    public Post getPost(@PathVariable Long postId) {
        return postService.findById(postId)
                .orElseThrow(PostException::notFound);
    }

    @GetMapping
    public String listComments(@PathVariable Long postId, Model model) {
        List<CommentComponent> comments = commentService.findByPost(postId);

        // usage L5 visitor
        StatisticsVisitor statsVisitor = new StatisticsVisitor();
        commentService.acceptVisitorForPost(postId, statsVisitor);
        List<String> commentDisplays = new ArrayList<>();
        DisplayVisitor displayVisitor = new DisplayVisitor();
        commentService.acceptVisitorForPost(postId, displayVisitor);

        model.addAttribute("comments", comments);
        model.addAttribute("commentDisplays", displayVisitor.getHtmlOutput());
        model.addAttribute("stats", statsVisitor);

        return "posts/post-detail";
    }

    @GetMapping("/{commentId}/replies")
    public String listReplies(@PathVariable Long commentId, Model model) {
        Comment comment = commentService.findCommentById(commentId);
        model.addAttribute("replies", comment.getChildren());
        model.addAttribute("commentId", commentId);
        return "posts/post-detail";
    }

    @GetMapping("/add")
    public String addCommentForm(Model model) {
        model.addAttribute("comment", new Comment());
        return "posts/post-detail";
    }

    @PostMapping("/add")
    public String addComment(@PathVariable Long postId,
            @ModelAttribute("comment") @Valid Comment comment,
            BindingResult bindingResult,
            Authentication authentication,
            Model model) {
        if (bindingResult.hasErrors()) {
            return "posts/post-detail";
        }

        // usage L5 Template 1
        // Formatowanie treści komentarza przed zapisaniem
        String formattedContent = commentFormatter.formatContent(comment.getContent());
        comment.setContent(formattedContent);

        try {
            User currentUser = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            Post post = postService.findById(postId)
                    .orElseThrow(() -> new RuntimeException("Post not found"));

            // usage L3 Facade 3
            Comment savedComment = contentFacade.addCommentToPost(postId, comment.getContent(), currentUser);

            // usage L4 mediator
            notificationMediator.notifyCommentAdded(post, savedComment, currentUser);
            // usage L6 observer
            PostSubject subject = new PostSubject(post, notificationService);
            PostObserver observer = new PostObserver(currentUser, notificationService);
            subject.subscribe(observer);
            subject.notifyObservers(savedComment);
            return "redirect:/posts/" + postId;
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "posts/post-detail";
        }
    }

    @GetMapping("/{commentId}/replies/add")
    public String addReplyForm(@PathVariable Long commentId, Model model) {
        model.addAttribute("reply", new CommentReply());
        model.addAttribute("commentId", commentId);
        return "posts/post-detail";
    }

    @PostMapping("/{commentId}/replies/add")
    public String addReply(@PathVariable Long postId,
            @PathVariable Long commentId,
            @ModelAttribute("reply") @Valid CommentReply reply,
            BindingResult bindingResult,
            Authentication authentication,
            Model model) {
        if (bindingResult.hasErrors()) {
            populateCommentsModel(postId, model);
            model.addAttribute("commentId", commentId);
            return "posts/post-detail";
        }

        try {
            User currentUser = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            Post post = postService.findById(postId)
                    .orElseThrow(() -> new RuntimeException("Post not found"));
            reply.setAuthor(currentUser);
            commentService.addChildToComment(commentId, reply);
            // usage L4 mediator
            notificationMediator.notifyCommentReplied(commentService.findCommentById(commentId), reply, currentUser,
                    post);
            return "redirect:/posts/" + postId;
        } catch (Exception e) {
            populateCommentsModel(postId, model);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("commentId", commentId);
            return "posts/post-detail";
        }
    }

    private void populateCommentsModel(Long postId, Model model) {
        List<CommentComponent> comments = commentService.findByPost(postId);

        // usage L5 visitor
        StatisticsVisitor statsVisitor = new StatisticsVisitor();
        commentService.acceptVisitorForPost(postId, statsVisitor);

        DisplayVisitor displayVisitor = new DisplayVisitor();
        commentService.acceptVisitorForPost(postId, displayVisitor);

        model.addAttribute("comments", comments);
        model.addAttribute("commentDisplays", displayVisitor.getHtmlOutput());
        model.addAttribute("stats", statsVisitor);
    }

    @GetMapping("/{commentId}/edit")
    public String editCommentForm(@PathVariable Long commentId, Model model) {
        CommentComponent comment = commentService.findById(commentId);
        model.addAttribute("comment", comment);
        return "comments/comment-edit-form";
    }

    @PostMapping("/{commentId}/edit")
    public String editComment(@PathVariable Long postId,
            @PathVariable Long commentId,
            @ModelAttribute("commentForm") @Valid CommentEditDTO commentForm,
            BindingResult bindingResult,
            Authentication authentication,
            Model model) {
        if (bindingResult.hasErrors()) {
            return "comments/comment-edit-form";
        }

        try {
            // usage L5 visitor
//            EditVisitor visitor = new EditVisitor(commentForm);
//            commentService.acceptVisitor(commentId, visitor);
            Comment comment = commentService.findCommentById(commentId);

            commentService.updateCommentContent(commentId, comment.getContent());

            // usage L5 Strategy 3
            // Powiadom autora posta o edycji komentarza
            Post post = postService.findById(postId).orElse(null);
            User currentUser = userService.findByUsername(authentication.getName()).orElse(null);

            if (post != null && currentUser != null && !currentUser.equals(post.getAuthor())) {
                // Fix builder method calls - remove the reference to from()
                Notification notification = Notification.builder()
                        .recipient(post.getAuthor())
                        .message("Komentarz w Twoim poście został edytowany przez " + currentUser.getUsername())
                        .type(NotificationEvent.COMMENT_REPLIED)
                        .read(false)
                        .build();

                // Używamy strategii IN_APP dla powiadomień o edycji
                notificationService.sendNotification(post.getAuthor(), notification, "IN_APP");
            }

            return "redirect:/posts/" + postId;
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "comments/comment-edit-form";
        }
    }

    @GetMapping("/{commentId}/replies/{replyId}/delete")
    public String deleteReply(@PathVariable Long postId,
            @PathVariable Long commentId,
            @PathVariable Long replyId,
            Model model) {
        try {
            CommentComponent replyToDelete = commentService.findById(replyId);
            commentService.removeChildFromComment(commentId, replyToDelete);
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

    // usage L5 visitor
    @GetMapping("/statistics")
    @ResponseBody
    public Map<String, Integer> getCommentStatistics(@PathVariable Long postId) {
        StatisticsVisitor statsVisitor = new StatisticsVisitor();
        commentService.acceptVisitorForPost(postId, statsVisitor);

        return Map.of(
                "totalComments", statsVisitor.getTotalCount(),
                "rootComments", statsVisitor.getCommentCount(),
                "replies", statsVisitor.getReplyCount());
    }
}