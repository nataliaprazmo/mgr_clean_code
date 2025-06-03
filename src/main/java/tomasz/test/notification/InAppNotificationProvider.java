package tomasz.test.notification;

import org.springframework.stereotype.Component;
import tomasz.test.models.Notification;
import tomasz.test.models.user.User;

//t8 zasady2 - Implementacja dostawcy powiadomień wewnątrzaplikacyjnych (DIP)
/**
 * Implementacja dostawcy powiadomień wewnątrzaplikacyjnych
 * Implementacja zasady odwracania zależności (DIP)
 */
@Component
public class InAppNotificationProvider implements NotificationProvider {

  // usage t8 zasady2 - Implementacja metod interfejsu dla powiadomień w aplikacji
  @Override
  public void deliver(User recipient, Notification notification) {
    // Walidacja danych
    if (recipient.getUsername() == null || recipient.getUsername().isEmpty()) {
      throw new IllegalArgumentException("Username is missing for the recipient");
    }

    // Implementacja wyświetlania w aplikacji
    System.out.println("Wyświetlanie powiadomienia w aplikacji dla użytkownika: " + recipient.getUsername());
    System.out.println("Treść: " + notification.getMessage());
  }

  @Override
  public boolean canHandleType(String type) {
    return "IN_APP".equalsIgnoreCase(type);
  }

  @Override
  public String getProviderType() {
    return "IN_APP";
  }
  // end t8 zasady2
}
// end t8 zasady2
