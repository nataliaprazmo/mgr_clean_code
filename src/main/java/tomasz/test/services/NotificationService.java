package tomasz.test.services;

import tomasz.test.models.Notification;
import tomasz.test.models.user.User;

import java.util.List;
import java.util.Optional;

// needed for L4 mediator
public interface NotificationService {
    Notification save(Notification notification);

    Notification updateRead(Notification notification);

    List<Notification> findByRecipientIdOrderByCreatedAtDesc(Long userId);

    Long countUnreadNotifications(Long userId);

    Optional<Notification> findById(Long id);

    void markAllAsRead(Long userId);

    // start L5 Strategy 4
    /**
     * Wysyła powiadomienie używając określonej strategii
     * 
     * @param recipient    Użytkownik otrzymujący powiadomienie
     * @param notification Treść powiadomienia
     * @param strategyType Typ strategii (np. "EMAIL", "IN_APP")
     */
    void sendNotification(User recipient, Notification notification, String strategyType);

    /**
     * Wysyła powiadomienie używając domyślnej strategii
     * 
     * @param recipient    Użytkownik otrzymujący powiadomienie
     * @param notification Treść powiadomienia
     */
    void sendNotification(User recipient, Notification notification);
    // Koniec, L5 Strategy 4
}
