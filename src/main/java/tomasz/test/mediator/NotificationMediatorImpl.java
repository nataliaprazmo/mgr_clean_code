package tomasz.test.mediator;

import lombok.RequiredArgsConstructor;
import tomasz.test.models.Like;
import tomasz.test.models.Notification;
import tomasz.test.models.comments.Comment;
import tomasz.test.models.comments.CommentReply;
import tomasz.test.models.enums.NotificationEvent;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;
import tomasz.test.services.NotificationService;

// start L4 mediator - concrete mediator
@RequiredArgsConstructor
public class NotificationMediatorImpl implements NotificationMediator {
    private final NotificationService notificationService;

    @Override
    public void notifyCommentAdded(Post post, Comment comment, User commenter) {
        validateNotification(post.getAuthor(), commenter);

        createAndSendNotification(
                post.getAuthor(),
                NotificationEvent.COMMENT_ADDED,
                String.format("%s commented on your post: %s", commenter.getUsername(), post.getTitle()),
                post.getId());
    }

    @Override
    public void notifyPostLiked(Post post, Like like, User liker) {
        validateNotification(post.getAuthor(), liker);

        createAndSendNotification(
                post.getAuthor(),
                NotificationEvent.POST_LIKED,
                String.format("%s %s your post: %s",
                        liker.getUsername(),
                        like.isLike() ? "liked" : "disliked",
                        post.getTitle()),
                post.getId());
    }

    @Override
    public void notifyCommentReplied(Comment parentComment, CommentReply reply, User replier, Post post) {
        validateNotification(parentComment.getAuthor(), replier);

        createAndSendNotification(
                parentComment.getAuthor(),
                NotificationEvent.COMMENT_REPLIED,
                String.format("%s replied to your comment: %s", replier.getUsername(), parentComment.getContent()),
                post.getId());
    }

    private void validateNotification(User recipient, User actor) {
        if (recipient == null || actor == null) {
            throw new IllegalArgumentException("Recipient and actor cannot be null");
        }
        if (isSelfAction(recipient, actor)) {
            throw new IllegalStateException("Self-notifications are not allowed");
        }
    }

    private String truncate(String text, int length) {
        return text.length() > length ? text.substring(0, length) + "..." : text;
    }

    private boolean isSelfAction(User recipient, User actor) {
        return recipient.getId().equals(actor.getId());
    }

    private void createAndSendNotification(User recipient, NotificationEvent type, String message, Long referenceId) {
        Notification notification = Notification.builder()
                .recipient(recipient)
                .type(type)
                .message(message)
                .read(false)
                .referenceId(referenceId)
                .build();

        notificationService.save(notification);

        // usage L5 Strategy 1
        // Wybierz strategię bazując na typie powiadomienia
        String strategyType = determineStrategy(type);
        notificationService.sendNotification(recipient, notification, strategyType);
    }

    private String determineStrategy(NotificationEvent type) {
        switch (type) {
            case COMMENT_ADDED:
            case COMMENT_REPLIED:
                return "EMAIL"; // Powiadomienia o komentarzach są ważne - używamy email
            case POST_LIKED:
                return "IN_APP"; // Powiadomienia o polubieniach wyświetlamy w aplikacji
            default:
                return "IN_APP";
        }
    }
}
