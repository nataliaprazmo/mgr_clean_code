package tomasz.test.services;

import tomasz.test.models.user.User;

// t7 zasady1: Interfejs dla serwisu odpowiedzialnego za operacje na hasłach
public interface PasswordService {

  /**
   * Koduje hasło użytkownika jeśli jeszcze nie zostało zakodowane
   * 
   * @param user Użytkownik z hasłem do zakodowania
   * @return Użytkownik z zakodowanym hasłem
   */
  User encodePasswordIfNeeded(User user);
}
// end t7 zasady1
