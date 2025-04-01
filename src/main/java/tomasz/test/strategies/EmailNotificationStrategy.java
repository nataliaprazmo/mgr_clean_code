package tomasz.test.strategies;

import org.springframework.stereotype.Component;
import tomasz.test.models.Notification;
import tomasz.test.models.user.User;

//start L5 Strategy 2
/**
 * Implementacja strategii wysyłającej powiadomienia przez email
 */
@Component
public class EmailNotificationStrategy implements NotificationStrategy {

  @Override
  public void sendNotification(User recipient, Notification notification) {
    // Implementacja wysyłania emaila
    System.out.println("Wysyłanie powiadomienia email do: " + recipient.getEmail());
    System.out.println("Temat: Nowe powiadomienie");
    System.out.println("Treść: " + notification.getMessage());
  }

  @Override
  public String getStrategyName() {
    return "EMAIL";
  }
}
// Koniec, L5 Strategy 2
