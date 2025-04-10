package tomasz.test.services;

import tomasz.test.models.user.User;

// t7 zasady2: Interfejs do walidacji różnych aspektów użytkownika
public interface UserValidator {
  /**
   * Waliduje użytkownika
   * 
   * @param user Użytkownik do walidacji
   * @throws Exception Wyjątek rzucany jeśli walidacja się nie powiedzie
   */
  void validate(User user) throws Exception;
}
// end t7 zasady2
