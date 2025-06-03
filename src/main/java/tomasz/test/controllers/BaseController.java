package tomasz.test.controllers;

import org.springframework.ui.Model;
import tomasz.test.exceptions.CustomException;
import tomasz.test.exceptions.PostException;
import tomasz.test.loggers.DatabaseLogger;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;
import tomasz.test.observers.LogObserver;
import tomasz.test.observers.LogSubject;
import tomasz.test.services.LoggingService;

import org.springframework.security.core.Authentication;

import java.util.ArrayList;
import java.util.List;

/**
 * BaseController provides common functionality for controllers
 * Implements LogSubject to centralize logging functionality
 */
public abstract class BaseController implements LogSubject {
    
    private final List<LogObserver> observers = new ArrayList<>();
    
    protected BaseController() {
        // Initialize observers
        observers.add(DatabaseLogger.getInstance());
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
    
    /**
     * Helper method to add error message to model and return a view
     */
    protected String handleError(Model model, CustomException e, String redirectView) {
        notifyObservers("Error: " + e.getMessage());
        model.addAttribute("error", e.getMessage());
        return redirectView;
    }
    
    /**
     * Check if a user can edit a post
     */
    protected boolean canEditPost(Post post, User user) {
        if (user == null)
            return false;
            
        return user.getRoles().contains("ROLE_ADMIN") || 
               post.getAuthor().getId().equals(user.getId());
    }
}