package tomasz.test.observers;

import tomasz.test.models.Notification;
import tomasz.test.models.comments.Comment;
import tomasz.test.models.enums.NotificationEvent;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;
import tomasz.test.services.NotificationService;

// L6 start observer
public class PostObserver {
    private final User observer;
    private final NotificationService notificationService;
    
    public PostObserver(User observer, NotificationService notificationService) {
        this.observer = observer;
        this.notificationService = notificationService;
    }

    void update(Post post, Comment comment){
        if (post.getAuthor() == observer) {
            return;
        }

        if (comment.getAuthor() == observer) {
            return;
        }

        Notification notification = Notification.builder()
        .recipient(observer)
        .type(NotificationEvent.COMMENT_ADDED)
        .message(String.format("%s commented on post interesting you", comment.getAuthor().getUsername()))
        .read(false)
        .referenceId(post.getId())
        .build();

        notificationService.save(notification);
    }; 
}
