package tomasz.test.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import tomasz.test.exceptions.UserException;
import tomasz.test.models.Notification;
import tomasz.test.models.enums.NotificationEvent;
import tomasz.test.models.user.User;
import tomasz.test.services.NotificationService;
import tomasz.test.services.UserService;
import tomasz.test.services.CommentFormatterService;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/notifications")
public class NotificationController {
    private final NotificationService notificationService;
    private final UserService userService;
    private final CommentFormatterService commentFormatter; // Changed from CommentFormatter

    @ModelAttribute
    public void addNotificationsCount(Authentication authentication, Model model) {
        if (authentication != null && authentication.isAuthenticated()) {
            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(UserException::notFound);
            long unreadCount = notificationService.countUnreadNotifications(user.getId());
            model.addAttribute("unreadCount", unreadCount);
        }
    }

    @GetMapping
    public String getNotifications(Authentication authentication, Model model) {
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Notification> notifications = notificationService.findByRecipientIdOrderByCreatedAtDesc(user.getId());
        long unreadCount = notificationService.countUnreadNotifications(user.getId());

        model.addAttribute("notifications", notifications);
        model.addAttribute("unreadCount", unreadCount);
        return "notifications/list";
    }

    @PostMapping("/{id}/mark-read")
    public String markAsRead(@PathVariable Long id, Authentication authentication) {
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Notification notification = notificationService.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        if (!notification.getRecipient().getId().equals(user.getId())) {
            throw new AccessDeniedException("Not authorized to modify this notification");
        }

        notificationService.updateRead(notification);

        // usage L5 Template 3
        // Użycie formatera do formatowania treści powiadomienia zwrotnego
        String baseMessage = "Powiadomienie zostało oznaczone jako przeczytane";
        String formattedMessage = commentFormatter.formatContent(baseMessage);

        // usage L5 Strategy 2
        Notification confirmNotification = Notification.builder()
                .recipient(user)
                .message(formattedMessage) // Użyj sformatowanej wiadomości
                .type(NotificationEvent.COMMENT_ADDED)
                .createdAt(LocalDateTime.now())
                .read(true)
                .build();

        // Używamy strategii IN_APP
        notificationService.sendNotification(user, confirmNotification, "IN_APP");

        return "redirect:/notifications";
    }

    @PostMapping("/mark-all-read")
    public String markAllAsRead(Authentication authentication) {
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        notificationService.markAllAsRead(user.getId());
        return "redirect:/notifications";
    }
}