package tomasz.test.services;

import tomasz.test.models.Notification;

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
}
