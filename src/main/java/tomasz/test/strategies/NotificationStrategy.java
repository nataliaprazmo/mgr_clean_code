package tomasz.test.strategies;

import tomasz.test.models.Notification;
import tomasz.test.models.user.User;

//start L5 Strategy 1
/**
 * Interfejs definiujący strategię wysyłania powiadomień
 */
public interface NotificationStrategy {
  /**
   * Wysyła powiadomienie do użytkownika
   * 
   * @param recipient    Użytkownik otrzymujący powiadomienie
   * @param notification Treść powiadomienia
   */
  void sendNotification(User recipient, Notification notification);

  /**
   * Zwraca nazwę strategii
   * 
   * @return Identyfikator strategii
   */
  String getStrategyName();
}
// Koniec, L5 Strategy 1
