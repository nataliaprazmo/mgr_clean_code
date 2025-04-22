package tomasz.test.services;

import tomasz.test.models.Notification;

import java.util.List;
import java.util.Optional;

//t8 zasady3 - Segregowany interfejs odpowiedzialny tylko za odczytywanie powiadomień
/**
 * Interfejs odpowiedzialny za operacje odczytu powiadomień
 * Implementacja zasady segregacji interfejsów (ISP)
 */
public interface NotificationReader {
  /**
   * Znajduje powiadomienia odbiorcy posortowane według daty utworzenia malejąco
   */
  List<Notification> findByRecipientIdOrderByCreatedAtDesc(Long userId);

  /**
   * Liczy nieprzeczytane powiadomienia użytkownika
   */
  Long countUnreadNotifications(Long userId);

  /**
   * Znajduje powiadomienie po ID
   */
  Optional<Notification> findById(Long id);
}
// end t8 zasady3
