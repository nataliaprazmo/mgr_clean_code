package tomasz.test.observers;

import tomasz.test.models.Notification;
import tomasz.test.models.comment.Comment;
import tomasz.test.models.enums.NotificationEvent;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;
import tomasz.test.services.NotificationService;

// L6 start observer
public class PostObserver {
    // Stała dla formatu wiadomości powiadomienia
    private static final String NOTIFICATION_MESSAGE_FORMAT = "%s commented on post interesting you";

    private final User observer;
    private final NotificationService notificationService;

    public PostObserver(User observer, NotificationService notificationService) {
        this.observer = observer;
        this.notificationService = notificationService;
    }

//    void update(Post post, Comment comment){
//        if (post.getAuthor() == observer) {
//            return;
//        }
//
//        if (comment.getAuthor() == observer) {
//            return;
//        }
//
//        Notification notification = Notification.builder()
//                .recipient(observer)
//                .type(NotificationEvent.COMMENT_ADDED)
//                .message(String.format("%s commented on post interesting you", comment.getAuthor().getUsername()))
//                .read(false)
//                .referenceId(post.getId())
//                .build();
//
//        notificationService.save(notification);
//    };

    // wydzielenie różnych funkcjonalności do funkcji
    void update(Post post, Comment comment) {
        if (shouldSkipNotification(post, comment)) {
            return;
        }

        boolean isRead = false;
//        Notification notification = createCommentNotification(observer, comment, post.getId(), isRead);
        Notification notification = createCommentNotification(observer, comment, post.getId());
        notificationService.save(notification);
    }

    // T9 jedna rola funkcji
    private boolean shouldSkipNotification(Post post, Comment comment) {
        return isPostAuthor(post) || isCommentAuthor(comment);
    }

    // T9 jedna rola funkcji
    private boolean isPostAuthor(Post post) {
        return post.getAuthor() == observer;
    }

    // T9 jedna rola funkcji
    private boolean isCommentAuthor(Comment comment) {
        return comment.getAuthor() == observer;
    }

    // T9 jedna rola funkcji
    // T9 max 3 argumenty
//    private Notification createCommentNotification(User recipient, Comment comment, Long postId, boolean isRead) {
    private Notification createCommentNotification(User recipient, Comment comment, Long postId) {
        String message = formatNotificationMessage(comment.getAuthor().getUsername());

        return Notification.builder()
                .recipient(recipient)
                .type(NotificationEvent.COMMENT_ADDED)
                .message(message)
//                .read(isRead)
                .read(false)
                .referenceId(postId)
                .build();
    }

    // T9 jedna rola funkcji
    private String formatNotificationMessage(String username) {
        return String.format(NOTIFICATION_MESSAGE_FORMAT, username);
    }
}