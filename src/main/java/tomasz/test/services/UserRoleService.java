package tomasz.test.services;

import tomasz.test.models.user.User;

// t7 zasady1: Interfejs dla serwisu zarządzającego rolami użytkowników
public interface UserRoleService {

  /**
   * Przełącza rolę dla użytkownika (dodaje jeśli nie ma, usuwa jeśli istnieje)
   * 
   * @param userId ID użytkownika
   * @param role   Rola do przełączenia
   * @return true jeśli rola została dodana, false jeśli została usunięta
   */
  boolean toggleRole(Long userId, String role);

  /**
   * Sprawdza czy dany użytkownik jest ostatnim administratorem w systemie
   * 
   * @param user Użytkownik do sprawdzenia
   * @return true jeśli użytkownik jest ostatnim administratorem
   */
  boolean isLastAdmin(User user);
}
// end t7 zasady1
