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
import tomasz.test.services.UserValidator;
import tomasz.test.services.UserInitializer;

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

    // t7 zasady2: Lista walidatorów - pozwala na dodawanie nowych walidacji bez
    // modyfikacji tej klasy
    private final List<UserValidator> validators;

    // t7 zasady2: Inicjalizator użytkowników - pozwala na dostosowanie
    // inicjalizacji bez modyfikacji tej klasy
    private final UserInitializer userInitializer;
    // end t7 zasady2

    @Override
    public User registerUser(User user) {
        // t7 zasady2: Walidacja użytkownika poprzez wszystkie zarejestrowane walidatory
        for (UserValidator validator : validators) {
            try {
                validator.validate(user);
            } catch (Exception e) {
                if (e instanceof RuntimeException) {
                    throw (RuntimeException) e;
                } else {
                    throw new RuntimeException("Validation error", e);
                }
            }
        }

        // Dodanie domyślnej roli
        user.getRoles().add("ROLE_USER");
        // end t7 zasady2

        return saveUser(user);
    }

    @Override
    public User saveUser(User user) {
        // Delegacja odpowiedzialności za hasła do dedykowanego serwisu
        user = passwordService.encodePasswordIfNeeded(user);

        // t7 zasady2: Inicjalizacja użytkownika poprzez abstrakcję
        user = userInitializer.initialize(user);
        // end t7 zasady2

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
