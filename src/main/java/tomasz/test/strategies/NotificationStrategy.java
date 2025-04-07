package tomasz.test.strategies;

import tomasz.test.models.Notification;
import tomasz.test.models.user.User;

//start L5 Strategy 1

/**
 * Interfejs definiujący strategię wysyłania powiadomień
 */
public interface NotificationStrategy {
    void sendNotification(User recipient, Notification notification);

}
// Koniec, L5 Strategy 1
