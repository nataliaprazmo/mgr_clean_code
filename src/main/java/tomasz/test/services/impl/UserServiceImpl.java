package tomasz.test.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tomasz.test.exceptions.UserException;
import tomasz.test.models.user.User;
import tomasz.test.repositories.userRepository.UserRepository;
import tomasz.test.services.UserService;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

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
        // Don't encode if password is already encoded
        if (!user.getPassword().startsWith("$2a$")) {
            String rawPassword = user.getPassword();
            String encodedPassword = passwordEncoder.encode(rawPassword);
            log.info("Raw password: {}, Encoded: {}", rawPassword, encodedPassword);
            user.setPassword(encodedPassword);
        }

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
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(UserException::notFound);

        if (user.getRoles().contains("ROLE_ADMIN") && isLastAdmin(user)) {
            throw UserException.lastAdmin();
        }

        userRepository.delete(user);
    }

    @Override
    public long count() {
        return userRepository.count();
    }

    private boolean isLastAdmin(User user) {
        return userRepository.findAll().stream()
                .filter(u -> !u.getId().equals(user.getId()))
                .noneMatch(u -> u.getRoles().contains("ROLE_ADMIN"));
    }
}
