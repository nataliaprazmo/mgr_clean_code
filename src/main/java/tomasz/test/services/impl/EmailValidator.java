package tomasz.test.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import tomasz.test.exceptions.UserException;
import tomasz.test.models.user.User;
import tomasz.test.repositories.user.UserRepository;
import tomasz.test.services.UserValidator;

// t7 zasady2: Walidator adresu email
@Component
@Order(2)
@RequiredArgsConstructor
public class EmailValidator implements UserValidator {

  private final UserRepository userRepository;

  @Override
  public void validate(User user) throws Exception {
    if (userRepository.existsByEmail(user.getEmail())) {
      throw UserException.emailExists();
    }
  }
}
// end t7 zasady2
