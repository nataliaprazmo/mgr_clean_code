package tomasz.test.services;

import tomasz.test.models.Notification;
import tomasz.test.models.user.User;
import tomasz.test.notification.NotificationProvider;
import tomasz.test.repositories.notification.NotificationRepository;

import java.util.*;

//t8 zasady2 - Abstrakcyjna implementacja serwisu powiadomień (DIP)
/**
 * Abstrakcyjna implementacja serwisu powiadomień
 * Implementacja zasady odwracania zależności (DIP)
 */
public abstract class AbstractNotificationService implements NotificationService {
  // usage t8 zasady2 - Zależności od abstrakcji, a nie konkretnych implementacji
  protected final NotificationRepository notificationRepository;
  protected final List<NotificationProvider> notificationProviders;
  protected final String defaultProviderType;
  // end t8 zasady2

  public AbstractNotificationService(
      NotificationRepository notificationRepository,
      List<NotificationProvider> notificationProviders,
      String defaultProviderType) {
    this.notificationRepository = notificationRepository;
    this.notificationProviders = notificationProviders;
    this.defaultProviderType = defaultProviderType;
  }

  // usage t8 zasady2 - Implementacja metod serwisowych niezależna od metody
  // dostarczania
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

  protected NotificationProvider findProviderByType(String type) {
    return notificationProviders.stream()
        .filter(provider -> provider.canHandleType(type))
        .findFirst()
        .orElse(findDefaultProvider());
  }

  protected NotificationProvider findDefaultProvider() {
    return notificationProviders.stream()
        .filter(provider -> provider.canHandleType(defaultProviderType))
        .findFirst()
        .orElseThrow(() -> new IllegalStateException("No default notification provider configured"));
  }
  // end t8 zasady2
}
// end t8 zasady2
