package tomasz.test.mediator;

import lombok.RequiredArgsConstructor;
import tomasz.test.models.Like;
import tomasz.test.models.Notification;
import tomasz.test.models.comment.Comment;
import tomasz.test.models.comment.CommentReply;
import tomasz.test.models.enums.NotificationEvent;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;
import tomasz.test.services.NotificationService;

// start L4 mediator - concrete mediator
@RequiredArgsConstructor
public class NotificationMediatorImpl implements NotificationMediator {
    // Stałe dla usunięcia magicznych wartości
    private static final String EMAIL_STRATEGY = "EMAIL";
    private static final String IN_APP_STRATEGY = "IN_APP";
    private static final String NOTIFICATION_FORMAT_COMMENT = "%s commented on your post: %s";
    private static final String NOTIFICATION_FORMAT_LIKE = "%s %s your post: %s";
    private static final String NOTIFICATION_FORMAT_REPLY = "%s replied to your comment: %s";

    private final NotificationService notificationService;

    @Override
    public void notifyCommentAdded(Post post, Comment comment, User commenter) {
        validateNotification(post.getAuthor(), commenter);

        // wydzielenie różnych funkcjonalności do funkcji
        String message = formatCommentNotification(commenter.getUsername(), post.getTitle());
        sendPostNotification(post.getAuthor(), NotificationEvent.COMMENT_ADDED, message, post.getId());
    }

    @Override
    public void notifyPostLiked(Post post, Like like, User liker) {
        validateNotification(post.getAuthor(), liker);

        // wydzielenie różnych funkcjonalności do funkcji
        String message = formatLikeNotification(liker.getUsername(), like.isLike(), post.getTitle());
        sendPostNotification(post.getAuthor(), NotificationEvent.POST_LIKED, message, post.getId());
    }

    @Override
    public void notifyCommentReplied(Comment parentComment, CommentReply reply, User replier, Post post) {
        validateNotification(parentComment.getAuthor(), replier);

        // wydzielenie różnych funkcjonalności do funkcji
        String message = formatReplyNotification(replier.getUsername(), parentComment.getContent());
        sendPostNotification(parentComment.getAuthor(), NotificationEvent.COMMENT_REPLIED, message, post.getId());
    }

    // T9 jedna rola funkcji
    private void validateNotification(User recipient, User actor) {
        validateUsersNotNull(recipient, actor);
        validateNotSelfAction(recipient, actor);
    }

    // T9 jedna rola funkcji
    private void validateUsersNotNull(User recipient, User actor) {
        if (recipient == null || actor == null) {
            throw new IllegalArgumentException("Recipient and actor cannot be null");
        }
    }

    // T9 jedna rola funkcji
    private void validateNotSelfAction(User recipient, User actor) {
        if (isSameUser(recipient, actor)) {
            throw new IllegalStateException("Self-notifications are not allowed");
        }
    }

    // T9 jedna rola funkcji
    // T9 znacząca nazwa
    private boolean isSameUser(User recipient, User actor) {
        // Było: isSelfAction
        return recipient.getId().equals(actor.getId());
    }

    // T9 jedna rola funkcji
    private String formatCommentNotification(String username, String postTitle) {
        return String.format(NOTIFICATION_FORMAT_COMMENT, username, postTitle);
    }

    // T9 jedna rola funkcji
    private String formatLikeNotification(String username, boolean isLike, String postTitle) {
        String likeAction = isLike ? "liked" : "disliked";
        return String.format(NOTIFICATION_FORMAT_LIKE, username, likeAction, postTitle);
    }

    // T9 jedna rola funkcji
    private String formatReplyNotification(String username, String commentContent) {
        return String.format(NOTIFICATION_FORMAT_REPLY, username, commentContent);
    }

    // T9 jedna rola funkcji
    private void sendPostNotification(User recipient, NotificationEvent type, String message, Long referenceId) {
        // Było: createAndSendNotification
        Notification notification = createNotification(recipient, type, message, referenceId);
        saveAndSendNotification(recipient, notification, type);
    }

    // T9 jedna rola funkcji
    private Notification createNotification(User recipient, NotificationEvent type, String message, Long referenceId) {
        return Notification.builder()
                .recipient(recipient)
                .type(type)
                .message(message)
                .read(false)
                .referenceId(referenceId)
                .build();
    }

    // T9 jedna rola funkcji
    private void saveAndSendNotification(User recipient, Notification notification, NotificationEvent type) {
        notificationService.save(notification);
        String strategyType = determineNotificationStrategy(type);
        notificationService.sendNotification(recipient, notification, strategyType);
    }

    // T9 jedna rola funkcji
    private String determineNotificationStrategy(NotificationEvent type) {
        // Było: determineStrategy
        switch (type) {
            case COMMENT_ADDED:
            case COMMENT_REPLIED:
                return EMAIL_STRATEGY; // Powiadomienia o komentarzach są ważne - używamy email
            case POST_LIKED:
                return IN_APP_STRATEGY; // Powiadomienia o polubieniach wyświetlamy w aplikacji
            default:
                return IN_APP_STRATEGY;
        }
    }
}
