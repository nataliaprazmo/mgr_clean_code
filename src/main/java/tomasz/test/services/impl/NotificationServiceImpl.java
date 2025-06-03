package tomasz.test.services.impl;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import tomasz.test.models.Notification;
import tomasz.test.models.user.User;
import tomasz.test.repositories.notification.NotificationRepository;
import tomasz.test.services.NotificationService;
import tomasz.test.strategies.EmailNotificationStrategy;
import tomasz.test.strategies.InAppNotificationStrategy;
import tomasz.test.strategies.NotificationStrategy;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// needed for L4 mediator
@Primary
@Service
public class NotificationServiceImpl implements NotificationService {
    private final NotificationRepository notificationRepository;

    // start L5 Strategy 5
    // Mapa strategii powiadamiania
    private final Map<String, NotificationStrategy> strategies = new HashMap<>();
    // Strategia domyślna
    private static final String DEFAULT_STRATEGY = "IN_APP";

    @Autowired
    public NotificationServiceImpl(NotificationRepository notificationRepository,
                                   EmailNotificationStrategy emailStrategy,
                                   InAppNotificationStrategy inAppStrategy) {
        this.notificationRepository = notificationRepository;

        // Rejestracja dostępnych strategii
        strategies.put("EMAIL", emailStrategy);
        strategies.put("IN_APP", inAppStrategy);
    }
    // Koniec, L5 Strategy 5

    @Override
    public Notification save(Notification notification) {
        return notificationRepository.save(notification);
    }

    @Override
    public Notification updateRead(Notification notification) {
        notification.setRead(true);
        return notificationRepository.save(notification);
    }

    @Override
    public List<Notification> findByRecipientIdOrderByCreatedAtDesc(Long userId) {
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(userId);
    }

    @Override
    public Long countUnreadNotifications(Long userId) {
        return notificationRepository.countByRecipientIdAndReadFalse(userId);
    }

    @Override
    public Optional<Notification> findById(Long id) {
        return notificationRepository.findById(id);
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsRead(userId);
    }

    // start L5 Strategy 6
    @Override
    public void sendNotification(User recipient, Notification notification, String strategyType) {
        // Zapisz powiadomienie w bazie danych
        notification = save(notification);

        // Wybierz strategię lub użyj domyślnej, jeśli podana nie istnieje
        NotificationStrategy strategy = strategies.getOrDefault(strategyType, strategies.get(DEFAULT_STRATEGY));

        // Wyślij powiadomienie używając wybranej strategii
        strategy.sendNotification(recipient, notification);
    }

    @Override
    public void sendNotification(User recipient, Notification notification) {
        // Domyślnie używamy strategii IN_APP
        sendNotification(recipient, notification, DEFAULT_STRATEGY);
    }
    // Koniec, L5 Strategy 6
}
