package tomasz.test.services.impl;

import org.springframework.stereotype.Component;
import tomasz.test.models.user.User;
import tomasz.test.services.UserInitializer;

import java.util.HashSet;

// t7 zasady2: Standardowy inicjalizator użytkowników
@Component
public class DefaultUserInitializer implements UserInitializer {

  @Override
  public User initialize(User user) {
    if (user.getRoles() == null) {
      user.setRoles(new HashSet<>());
    }

    if (user.getRoles().isEmpty()) {
      user.getRoles().add("ROLE_USER");
    }

    return user;
  }
}
// end t7 zasady2
