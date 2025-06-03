package tomasz.test.observers;

import tomasz.test.models.comment.Comment;
import tomasz.test.models.comment.CommentComponent;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;
import tomasz.test.services.NotificationService;

import java.util.ArrayList;
import java.util.List;

// L6 start observer
public class PostSubject {
    private final Post post;
    private List<PostObserver> observers = new ArrayList<>();

//    public PostSubject(Post post, NotificationService notificationService) {
//        this.post = post;
//        post.getComments().forEach(comment -> {
//            observers.add( new PostObserver (comment.getAuthor(), notificationService));
//        });
//    }

    public PostSubject(Post post, NotificationService notificationService) {
        this.post = post;
        initializeObservers(notificationService);
    }

    // wydzielenie różnych funkcjonalności do funkcji
    private void initializeObservers(NotificationService notificationService) {
        for (CommentComponent comment : post.getComments()) {
            addObserverForComment((Comment) comment, notificationService);
        }
    }

    // T9 jedna rola funkcji
    private void addObserverForComment(Comment comment, NotificationService notificationService) {
        PostObserver observer = createObserver(comment.getAuthor(), notificationService);
        observers.add(observer);
    }

    // T9 jedna rola funkcji
    private PostObserver createObserver(User author, NotificationService notificationService) {
        return new PostObserver(author, notificationService);
    }

    public void subscribe(PostObserver observer) {
        if (isAlreadySubscribed(observer)) {
            return;
        }
        observers.add(observer);
    }

    // T9 jedna rola funkcji
    private boolean isAlreadySubscribed(PostObserver observer) {
        return observers.contains(observer);
    }

    public void unsubscribe(PostObserver observer) {
        observers.remove(observer);
    }

    // T9 jedna rola funkcji
    public void notifyObservers(Comment comment) {
        notifyAllObservers(comment);
    }

    // T9 jedna rola funkcji
    private void notifyAllObservers(Comment comment) {
        for (PostObserver observer : observers) {
            notifySingleObserver(observer, comment);
        }
    }

    // T9 jedna rola funkcji
    private void notifySingleObserver(PostObserver observer, Comment comment) {
        observer.update(post, comment);
    }
}