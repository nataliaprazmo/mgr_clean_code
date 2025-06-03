package tomasz.test.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import tomasz.test.exceptions.UserException;
import tomasz.test.models.user.User;
import tomasz.test.repositories.user.UserRepository;
import tomasz.test.services.UserValidator;

// t7 zasady2: Walidator nazwy użytkownika
@Component
@Order(1)
@RequiredArgsConstructor
public class UsernameValidator implements UserValidator {

  private final UserRepository userRepository;

  @Override
  public void validate(User user) throws Exception {
    if (userRepository.existsByUsername(user.getUsername())) {
      throw UserException.usernameExists();
    }
  }
}
// end t7 zasady2
