package tomasz.test.services;

import tomasz.test.models.user.User;

// t7 zasady2: Interfejs do inicjalizacji użytkowników
public interface UserInitializer {
  /**
   * Inicjalizuje użytkownika, np. ustawiając domyślne role
   * 
   * @param user Użytkownik do inicjalizacji
   * @return Zainicjalizowany użytkownik
   */
  User initialize(User user);
}
// end t7 zasady2
