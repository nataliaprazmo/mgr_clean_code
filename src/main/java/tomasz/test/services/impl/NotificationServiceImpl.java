package tomasz.test.services.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tomasz.test.models.Notification;
import tomasz.test.repositories.NotificationRepository;
import tomasz.test.services.NotificationService;

import java.util.List;
import java.util.Optional;

// needed for L4 mediator
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    private final NotificationRepository notificationRepository;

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
}
