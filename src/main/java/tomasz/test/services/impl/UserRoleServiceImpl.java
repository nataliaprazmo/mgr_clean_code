package tomasz.test.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tomasz.test.exceptions.UserException;
import tomasz.test.models.user.User;
import tomasz.test.repositories.user.UserRepository;
import tomasz.test.services.UserRoleService;

// t7 zasady1: Nowa klasa odpowiedzialna tylko za zarządzanie rolami użytkowników
@Service
@RequiredArgsConstructor
public class UserRoleServiceImpl implements UserRoleService {

  private final UserRepository userRepository;

  @Override
  public boolean toggleRole(Long userId, String role) {
    User user = userRepository.findById(userId)
        .orElseThrow(UserException::notFound);

    boolean hasRole = user.getRoles().contains(role);
    if (hasRole) {
      // Prevent removing last admin
      if (role.equals("ROLE_ADMIN") && isLastAdmin(user)) {
        throw UserException.lastAdmin();
      }
      user.getRoles().remove(role);
    } else {
      user.getRoles().add(role);
    }

    userRepository.save(user);
    return !hasRole; // returns true if role was added, false if removed
  }

  @Override
  public boolean isLastAdmin(User user) {
    return userRepository.findAll().stream()
        .filter(u -> !u.getId().equals(user.getId()))
        .noneMatch(u -> u.getRoles().contains("ROLE_ADMIN"));
  }
}
// end t7 zasady1
