package tomasz.test.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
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

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.function.Predicate;

// t8 zasady1 - Convert to abstract base class to support LSP implementations
// t7 zasady1: Klasa UserServiceImpl ma teraz jedną odpowiedzialność - zarządzanie podstawowymi danymi użytkownika
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public abstract class UserServiceImpl implements UserService {

    // t7 zasady2: Zależności wstrzykiwane przez konstruktor
    private final UserRepository userRepository;
    private final PasswordService passwordService;
    private final UserRoleService userRoleService;

    // t7 zasady2: Lista walidatorów - pozwala na dodawanie nowych walidacji bez modyfikacji tej klasy
    private final List<UserValidator> validatorBeans;

    // t7 zasady2: Inicjalizator użytkowników - pozwala na dostosowanie inicjalizacji bez modyfikacji tej klasy
    private final UserInitializer userInitializer;

    // t7 zasady3: Mapa funkcji walidujących dla różnych aspektów użytkownika
    private final Map<String, Predicate<User>> validatorFunctions = new HashMap<>();

    // t7 zasady3: Konfiguracja sterowana danymi dla operacji na użytkownikach
    private final Map<String, Object> userServiceConfig = new HashMap<>();

    protected final PasswordEncoder passwordEncoder;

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
        validatorFunctions.put("username", user -> {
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
        validatorFunctions.put("email", user -> {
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
        validatorFunctions.put("password", user -> {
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

    // t8 zasady: Template method that can be overridden by subclasses
    protected void prepareUserBeforeRegistration(User user) {
        // Default implementation - just add the base role
        user.getRoles().add("ROLE_USER");
    }

    @Override
    public User registerUser(User user) {
        // t7 zasady2: Walidacja użytkownika poprzez wszystkie zarejestrowane walidatory
        for (UserValidator validator : validatorBeans) {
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

        // t7 zasady3: Walidacja użytkownika na podstawie aktywnych walidatorów z konfiguracji
        List<String> activeValidators = (List<String>) userServiceConfig.getOrDefault("activeValidators",
                Arrays.asList("username", "email"));

        for (String validatorName : activeValidators) {
            Predicate<User> validator = validatorFunctions.get(validatorName);
            if (validator != null) {
                validator.test(user); // Wykonaj walidację, która rzuci wyjątek w przypadku błędu
            }
        }

        // t8 zasady: Wywołanie metody szablonowej
        prepareUserBeforeRegistration(user);

        return saveUser(user);
    }

    @Override
    public User saveUser(User user) {
        // t7 zasady2: Delegacja odpowiedzialności za hasła do dedykowanego serwisu
        user = passwordService.encodePasswordIfNeeded(user);

        // t7 zasady2: Inicjalizacja użytkownika poprzez abstrakcję
        user = userInitializer.initialize(user);

        // t7 zasady3: Inicjalizacja użytkownika bazująca na konfiguracji
        if (user.getRoles() == null) {
            user.setRoles(new HashSet<>());
        }

        if (user.getRoles().isEmpty()) {
            String defaultRole = (String) userServiceConfig.getOrDefault("defaultRole", "ROLE_USER");
            user.getRoles().add(defaultRole);
        }

        // t8 zasady: Hook method before save
        beforeUserSave(user);

        User savedUser = userRepository.save(user);
        log.info("Saved user {} with roles: {} and password hash: {}",
                savedUser.getUsername(), savedUser.getRoles(), savedUser.getPassword());

        // t8 zasady: Hook method after save
        afterUserSave(savedUser);

        return savedUser;
    }

    // t8 zasady: Hook methods for subclasses to extend functionality
    protected void beforeUserSave(User user) {
        // Default implementation does nothing
    }

    protected void afterUserSave(User user) {
        // Default implementation does nothing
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
        // t7 zasady2: Delegacja odpowiedzialności za zarządzanie rolami do dedykowanego serwisu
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
        validatorFunctions.put(name, validator);
    }

    // Usuń walidator
    public void removeValidator(String name) {
        validatorFunctions.remove(name);
    }

    // Aktywuj/deaktywuj walidator
    public void setValidatorActive(String name, boolean active) {
        List<String> activeValidators = new ArrayList<>(
                (List<String>) userServiceConfig.getOrDefault("activeValidators", new ArrayList<>()));

        if (active && !activeValidators.contains(name)) {
            activeValidators.add(name);
        } else if (!active) {
            activeValidators.remove(name);
        }

        userServiceConfig.put("activeValidators", activeValidators);
    }
}
