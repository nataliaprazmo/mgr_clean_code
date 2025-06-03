package tomasz.test.strategies;

import org.springframework.stereotype.Component;
import tomasz.test.models.Notification;
import tomasz.test.models.user.User;

//start L5 Strategy 3

/**
 * Implementacja strategii wyświetlającej powiadomienia w aplikacji
 */
@Component
public class InAppNotificationStrategy implements NotificationStrategy {

//    public void sendNotification(User recipient, Notification notification) {
//        // Implementacja wyświetlania w aplikacji
//        System.out.println("Wyświetlanie powiadomienia w aplikacji dla użytkownika: " + recipient.getUsername());
//        System.out.println("Treść: " + notification.getMessage());
//    }

    @Override
    public void sendNotification(User recipient, Notification notification) {
        // Należy obsłużyć przypadek braku nazwy użytkownika
        if (recipient.getUsername() == null || recipient.getUsername().isEmpty()) {
            throw new IllegalArgumentException("Username is missing for the recipient");
        }

        displayInAppNotification(recipient, notification);
    }

    // Wydzielona metoda odpowiedzialna tylko za wyświetlenie powiadomienia
    // T9 jedna rola funkcji
    private void displayInAppNotification(User recipient, Notification notification) {
        // Implementacja wyświetlania w aplikacji
        System.out.println("Wyświetlanie powiadomienia w aplikacji dla użytkownika: " + recipient.getUsername());
        System.out.println("Treść: " + notification.getMessage());
    }

}
// Koniec, L5 Strategy 3
