package tomasz.test.notification;

import tomasz.test.models.Notification;
import tomasz.test.models.user.User;

//t8 zasady2 - Abstrakcja wysokiego poziomu dla dostawców powiadomień (DIP)
/**
 * Interfejs wysokiego poziomu dla dostawców powiadomień
 * Implementacja zasady odwracania zależności (DIP)
 */
public interface NotificationProvider {
  // usage t8 zasady2 - Podstawowe operacje powiadomień wyabstrahowane od
  // implementacji
  void deliver(User recipient, Notification notification);

  boolean canHandleType(String type);

  String getProviderType();
  // end t8 zasady2
}
// end t8 zasady2
