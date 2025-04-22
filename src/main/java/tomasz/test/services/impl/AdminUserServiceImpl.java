package tomasz.test.services.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tomasz.test.models.user.User;
import tomasz.test.repositories.user.UserRepository;

//t8 zasady1 - Admin user service implementation
@Service
public class AdminUserServiceImpl extends UserServiceImpl {

  public AdminUserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    super(userRepository, passwordEncoder);
  }

  @Override
  protected void prepareUserBeforeRegistration(User user) {
    // For admin users, we replace the default roles with admin role
    user.getRoles().add("ROLE_ADMIN");
  }

  @Override
  protected void beforeUserSave(User user) {
    // Additional security checks for admin users
    // For example, ensure they have a strong password
  }
}
// end t8 zasady1
