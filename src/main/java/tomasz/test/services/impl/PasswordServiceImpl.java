package tomasz.test.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tomasz.test.models.user.User;
import tomasz.test.services.PasswordService;

// t7 zasady1: Nowa klasa odpowiedzialna tylko za operacje na hasłach
@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordServiceImpl implements PasswordService {

  private final PasswordEncoder passwordEncoder;

  @Override
  public User encodePasswordIfNeeded(User user) {
    // Don't encode if password is already encoded
    if (!user.getPassword().startsWith("$2a$")) {
      String rawPassword = user.getPassword();
      String encodedPassword = passwordEncoder.encode(rawPassword);
      log.info("Raw password: {}, Encoded: {}", rawPassword, encodedPassword);
      user.setPassword(encodedPassword);
    }
    return user;
  }
}
// end t7 zasady1
