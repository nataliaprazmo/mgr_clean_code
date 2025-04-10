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

//    public void sendNotification(User recipient, Notification notification) {
//        // Implementacja wysyłania emaila
//        System.out.println("Wysyłanie powiadomienia email do: " + recipient.getEmail());
//        System.out.println("Temat: Nowe powiadomienie");
//        System.out.println("Treść: " + notification.getMessage());
//    }

    @Override
    public void sendNotification(User recipient, Notification notification) {
        // Należy obsłużyć przypadek braku adresu email
        if (recipient.getEmail() == null || recipient.getEmail().isEmpty()) {
            throw new IllegalArgumentException("Email address is missing for the recipient");
        }

        sendEmailMessage(recipient, notification);
    }

    // Wydzielona metoda odpowiedzialna tylko za wysłanie wiadomości
    // T9 jedna rola funkcji
    private void sendEmailMessage(User recipient, Notification notification) {
        // Implementacja wysyłania emaila
        System.out.println("Wysyłanie powiadomienia email do: " + recipient.getEmail());
        System.out.println("Temat: Nowe powiadomienie");
        System.out.println("Treść: " + notification.getMessage());
    }

}
// Koniec, L5 Strategy 2
