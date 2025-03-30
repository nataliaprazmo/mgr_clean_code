package tomasz.test.observers;

import java.util.ArrayList;
import java.util.List;

import tomasz.test.models.comments.Comment;
import tomasz.test.models.post.Post;
import tomasz.test.services.NotificationService;

// L6 start observer
public class PostSubject {
    final private Post post;
    private List<PostObserver> observers = new ArrayList<>();
    
    public PostSubject(Post post, NotificationService notificationService) {
        this.post = post;
        post.getComments().forEach(comment -> {
            observers.add( new PostObserver (comment.getAuthor(), notificationService));
        });
    }

    public void subscribe(PostObserver observer) {
        if (observers.contains(observer)) {
            return;
        }
        observers.add(observer);
    }

    public void unsubscribe(PostObserver observer) {
        observers.remove(observer);
    }

    public void notifyObservers(Comment comment) {
        for (PostObserver observer : observers) {
            observer.update(post, comment);
        }
    }
}