package tomasz.test.notification;

import org.springframework.stereotype.Component;
import tomasz.test.models.Notification;
import tomasz.test.models.user.User;

//t8 zasady2 - Implementacja dostawcy powiadomień przez email (DIP)
/**
 * Implementacja dostawcy powiadomień przez email
 * Implementacja zasady odwracania zależności (DIP)
 */
@Component
public class EmailNotificationProvider implements NotificationProvider {

  // usage t8 zasady2 - Implementacja metod interfejsu dla dostarczania emailem
  @Override
  public void deliver(User recipient, Notification notification) {
    // Walidacja danych
    if (recipient.getEmail() == null || recipient.getEmail().isEmpty()) {
      throw new IllegalArgumentException("Email address is missing for the recipient");
    }

    // Implementacja wysyłania emaila
    System.out.println("Wysyłanie powiadomienia email do: " + recipient.getEmail());
    System.out.println("Temat: Nowe powiadomienie");
    System.out.println("Treść: " + notification.getMessage());
  }

  @Override
  public boolean canHandleType(String type) {
    return "EMAIL".equalsIgnoreCase(type);
  }

  @Override
  public String getProviderType() {
    return "EMAIL";
  }
  // end t8 zasady2
}
// end t8 zasady2
