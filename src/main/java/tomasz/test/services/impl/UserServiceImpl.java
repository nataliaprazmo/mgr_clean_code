package tomasz.test.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tomasz.test.exceptions.UserException;
import tomasz.test.models.user.User;
import tomasz.test.repositories.user.UserRepository;
import tomasz.test.services.UserService;
import tomasz.test.services.UserRoleService;
import tomasz.test.services.PasswordService;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

// t7 zasady1: Klasa UserServiceImpl ma teraz jedną odpowiedzialność - zarządzanie podstawowymi danymi użytkownika
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordService passwordService;
    private final UserRoleService userRoleService;

    @Override
    public User registerUser(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw UserException.usernameExists();
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw UserException.emailExists();
        }

        user.getRoles().add("ROLE_USER");
        return saveUser(user);
    }

    @Override
    public User saveUser(User user) {
        // Delegacja odpowiedzialności za hasła do dedykowanego serwisu
        user = passwordService.encodePasswordIfNeeded(user);

        if (user.getRoles() == null) {
            user.setRoles(new HashSet<>());
        }

        if (user.getRoles().isEmpty()) {
            user.getRoles().add("ROLE_USER");
        }

        User savedUser = userRepository.save(user);
        log.info("Saved user {} with roles: {} and password hash: {}",
                savedUser.getUsername(), savedUser.getRoles(), savedUser.getPassword());
        return savedUser;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public Optional<User> findById(Long userId) {
        return userRepository.findById(userId);
    }

    @Override
    public boolean toggleRole(Long userId, String role) {
        // Delegacja odpowiedzialności za zarządzanie rolami do dedykowanego serwisu
        return userRoleService.toggleRole(userId, role);
    }

    @Override
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(UserException::notFound);

        if (user.getRoles().contains("ROLE_ADMIN") && userRoleService.isLastAdmin(user)) {
            throw UserException.lastAdmin();
        }

        userRepository.delete(user);
    }

    @Override
    public long count() {
        return userRepository.count();
    }
}
// end t7 zasady1
