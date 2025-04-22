package tomasz.test.services;

import tomasz.test.models.Notification;
import tomasz.test.models.user.User;

//t8 zasady3 - Segregowany interfejs odpowiedzialny tylko za wysyłanie powiadomień
/**
 * Interfejs odpowiedzialny tylko za wysyłanie powiadomień
 * Implementacja zasady segregacji interfejsów (ISP)
 */
public interface NotificationSender {
  /**
   * Wysyła powiadomienie używając określonej strategii
   */
  void sendNotification(User recipient, Notification notification, String strategyType);

  /**
   * Wysyła powiadomienie używając domyślnej strategii
   */
  void sendNotification(User recipient, Notification notification);
}
// end t8 zasady3
