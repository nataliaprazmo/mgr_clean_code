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

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;

// t7 zasady1: Klasa UserServiceImpl ma teraz jedną odpowiedzialność - zarządzanie podstawowymi danymi użytkownika
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordService passwordService;
    private final UserRoleService userRoleService;

    // t7 zasady3: Konfiguracja sterowana danymi dla operacji na użytkownikach
    private final Map<String, Object> userServiceConfig = new HashMap<>();

    // t7 zasady3: Mapa funkcji walidujących dla różnych aspektów użytkownika
    private final Map<String, Predicate<User>> validators = new HashMap<>();

    // t7 zasady3: Inicjalizacja domyślnych ustawień
    {
        // Konfiguracja domyślnych ustawień
        userServiceConfig.put("defaultRole", "ROLE_USER");
        userServiceConfig.put("requireEmail", true);
        userServiceConfig.put("requireUsername", true);
        userServiceConfig.put("minPasswordLength", 8);
        userServiceConfig.put("activeValidators", Arrays.asList("username", "email", "password"));
    }

    // t7 zasady3: Inicjalizacja walidatorów po wstrzyknięciu zależności
    @PostConstruct
    private void initValidators() {
        // Walidator nazwy użytkownika
        validators.put("username", user -> {
            if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
                if ((boolean) userServiceConfig.getOrDefault("requireUsername", true)) {
                    throw new IllegalArgumentException("Username is required");
                }
                return true;
            }
            if (userRepository.existsByUsername(user.getUsername())) {
                throw UserException.usernameExists();
            }
            return true;
        });

        // Walidator adresu email
        validators.put("email", user -> {
            if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
                if ((boolean) userServiceConfig.getOrDefault("requireEmail", true)) {
                    throw new IllegalArgumentException("Email is required");
                }
                return true;
            }
            if (userRepository.existsByEmail(user.getEmail())) {
                throw UserException.emailExists();
            }
            return true;
        });

        // Walidator hasła
        validators.put("password", user -> {
            if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
                throw new IllegalArgumentException("Password is required");
            }
            int minLength = (int) userServiceConfig.getOrDefault("minPasswordLength", 8);
            if (user.getPassword().length() < minLength) {
                throw new IllegalArgumentException("Password must be at least " + minLength + " characters long");
            }
            return true;
        });
    }
    // end t7 zasady3

    @Override
    public User registerUser(User user) {
        // t7 zasady3: Walidacja użytkownika na podstawie aktywnych walidatorów z
        // konfiguracji
        List<String> activeValidators = (List<String>) userServiceConfig.getOrDefault("activeValidators",
                Arrays.asList("username", "email"));

        for (String validatorName : activeValidators) {
            Predicate<User> validator = validators.get(validatorName);
            if (validator != null) {
                validator.test(user); // Wykonaj walidację, która rzuci wyjątek w przypadku błędu
            }
        }

        // Dodanie domyślnej roli z konfiguracji
        String defaultRole = (String) userServiceConfig.getOrDefault("defaultRole", "ROLE_USER");
        user.getRoles().add(defaultRole);
        // end t7 zasady3

        return saveUser(user);
    }

    @Override
    public User saveUser(User user) {
        // Delegacja odpowiedzialności za hasła do dedykowanego serwisu
        user = passwordService.encodePasswordIfNeeded(user);

        // t7 zasady3: Inicjalizacja użytkownika bazująca na konfiguracji
        if (user.getRoles() == null) {
            user.setRoles(new HashSet<>());
        }

        if (user.getRoles().isEmpty()) {
            String defaultRole = (String) userServiceConfig.getOrDefault("defaultRole", "ROLE_USER");
            user.getRoles().add(defaultRole);
        }
        // end t7 zasady3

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

    // t7 zasady3: Metody do zarządzania konfiguracją i walidatorami
    public void setUserConfig(String key, Object value) {
        userServiceConfig.put(key, value);
    }

    public Object getUserConfig(String key) {
        return userServiceConfig.get(key);
    }

    // Dodaj niestandardowy walidator
    public void addValidator(String name, Predicate<User> validator) {
        validators.put(name, validator);
    }

    // Usuń walidator
    public void removeValidator(String name) {
        validators.remove(name);
    }

    // Aktywuj/deaktywuj walidator
    public void setValidatorActive(String name, boolean active) {
        List<String> activeValidators = new ArrayList<>(
                (List<String>) userServiceConfig.getOrDefault("activeValidators", new ArrayList<String>()));

        if (active && !activeValidators.contains(name)) {
            activeValidators.add(name);
        } else if (!active) {
            activeValidators.remove(name);
        }

        userServiceConfig.put("activeValidators", activeValidators);
    }
    // end t7 zasady3
}
// end t7 zasady1
