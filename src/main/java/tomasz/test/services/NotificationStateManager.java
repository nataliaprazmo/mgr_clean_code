package tomasz.test.services;

import tomasz.test.models.Notification;

//t8 zasady3 - Segregowany interfejs odpowiedzialny za zarządzanie stanem powiadomień
/**
 * Interfejs odpowiedzialny za zarządzanie stanem powiadomień
 * Implementacja zasady segregacji interfejsów (ISP)
 */
public interface NotificationStateManager {
  /**
   * Zapisuje powiadomienie
   */
  Notification save(Notification notification);

  /**
   * Aktualizuje status powiadomienia na przeczytane
   */
  Notification updateRead(Notification notification);

  /**
   * Oznacza wszystkie powiadomienia użytkownika jako przeczytane
   */
  void markAllAsRead(Long userId);
}
// end t8 zasady3
