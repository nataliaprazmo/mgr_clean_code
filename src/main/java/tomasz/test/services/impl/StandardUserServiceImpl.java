package tomasz.test.services.impl;

import org.springframework.context.annotation.Primary;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tomasz.test.repositories.user.UserRepository;

//t8 zasady1 - Concrete implementation of the base UserServiceImpl
@Service
@Primary // Mark as the primary implementation to be injected by default
public class StandardUserServiceImpl extends UserServiceImpl {

  public StandardUserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    super(userRepository, passwordEncoder);
  }

  // Uses all the default behavior from the parent class
}
// end t8 zasady1
