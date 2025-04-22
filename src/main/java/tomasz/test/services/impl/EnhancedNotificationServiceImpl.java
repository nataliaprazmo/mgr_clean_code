package tomasz.test.services.impl;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tomasz.test.models.Notification;
import tomasz.test.models.user.User;
import tomasz.test.notification.NotificationProvider;
import tomasz.test.repositories.notification.NotificationRepository;
import tomasz.test.services.AbstractNotificationService;

import java.util.List;

//t8 zasady2 - Konkretna implementacja serwisu powiadomień (DIP)
/**
 * Ulepszona implementacja serwisu powiadomień, korzystająca z dostawców
 * powiadomień
 * Implementacja zasady odwracania zależności (DIP)
 */
@Service
public class EnhancedNotificationServiceImpl extends AbstractNotificationService {

  private static final String DEFAULT_NOTIFICATION_TYPE = "IN_APP";

  // usage t8 zasady2 - Wstrzykiwanie zależności przez konstruktor
  @Autowired
  public EnhancedNotificationServiceImpl(
      NotificationRepository notificationRepository,
      List<NotificationProvider> notificationProviders) {
    super(notificationRepository, notificationProviders, DEFAULT_NOTIFICATION_TYPE);
  }
  // end t8 zasady2

  @Override
  @Transactional
  public void markAllAsRead(Long userId) {
    notificationRepository.markAllAsRead(userId);
  }

  // usage t8 zasady2 - Użycie abstrakcji dostawcy bez znajomości konkretnej
  // implementacji
  @Override
  public void sendNotification(User recipient, Notification notification, String providerType) {
    // Zapisz powiadomienie w bazie danych
    notification = save(notification);

    // Znajdź odpowiedniego dostawcę powiadomień
    NotificationProvider provider = findProviderByType(providerType);

    // Dostarcz powiadomienie
    provider.deliver(recipient, notification);
  }

  @Override
  public void sendNotification(User recipient, Notification notification) {
    sendNotification(recipient, notification, defaultProviderType);
  }
  // end t8 zasady2
}
// end t8 zasady2
