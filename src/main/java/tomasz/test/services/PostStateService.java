package tomasz.test.services;

import org.springframework.stereotype.Service;
import tomasz.test.exceptions.PostException;
import tomasz.test.exceptions.UserException;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;
import tomasz.test.observers.LogObserver;
import tomasz.test.observers.LogSubject;
import tomasz.test.loggers.DatabaseLogger;

import java.util.ArrayList;
import java.util.List;

/**
 * Service responsible for managing post states
 * Implements state transitions (publish, archive, draft)
 */
@Service
public class PostStateService implements LogSubject {
    
    private final PostService postService;
    private final List<LogObserver> observers = new ArrayList<>();
    
    public PostStateService(PostService postService) {
        this.postService = postService;
        observers.add(DatabaseLogger.getInstance());
    }
    
    public Post publishPost(Long postId, User user) {
        Post post = postService.findById(postId)
                .orElseThrow(PostException::notFound);
                
        if (!canEditPost(post, user)) {
            throw PostException.unauthorized();
        }
        
        post = post.publish(user);
        notifyObservers("Post published, ID: " + postId + " by user: " + user.getUsername());
        return postService.save(post);
    }
    
    public Post archivePost(Long postId, User user) {
        Post post = postService.findById(postId)
                .orElseThrow(PostException::notFound);
                
        if (!canEditPost(post, user)) {
            throw PostException.unauthorized();
        }
        
        post = post.archive(user);
        notifyObservers("Post archived, ID: " + postId + " by user: " + user.getUsername());
        return postService.save(post);
    }
    
    public Post draftPost(Long postId, User user) {
        Post post = postService.findById(postId)
                .orElseThrow(PostException::notFound);
                
        if (!canEditPost(post, user)) {
            throw PostException.unauthorized();
        }
        
        post = post.draft(user);
        notifyObservers("Post set to draft, ID: " + postId + " by user: " + user.getUsername());
        return postService.save(post);
    }
    
    private boolean canEditPost(Post post, User user) {
        if (user == null)
            return false;
            
        return user.getRoles().contains("ROLE_ADMIN") || 
               post.getAuthor().getId().equals(user.getId());
    }
    
    @Override
    public void subscribe(LogObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void unsubscribe(LogObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(String message) {
        for (LogObserver observer : observers) {
            observer.update(message);
        }
    }
}