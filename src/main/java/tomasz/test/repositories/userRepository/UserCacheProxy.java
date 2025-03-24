package tomasz.test.repositories.userRepository;

import tomasz.test.models.User;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public class UserCacheProxy implements CustomUserRepository {
    private final CustomUserRepository customUserRepository;
    private final HashMap<Long, User> cache = new HashMap<>();

    public UserCacheProxy(CustomUserRepository customUserRepository) {
        this.customUserRepository = customUserRepository;
        List<User> users = customUserRepository.findAll();
        users.forEach(user -> cache.put(user.getId(), user));
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return cache.values().stream()
                .filter(user -> username.equals(user.getUsername()))
                .findFirst();
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return cache.values().stream()
                .filter(user -> email.equalsIgnoreCase(user.getEmail()))
                .findFirst();
    }

    @Override
    public boolean existsByUsername(String username) {
        return cache.values().stream()
                .anyMatch(user -> username.equals(user.getUsername()));
    }

    @Override
    public boolean existsByEmail(String email) {
        return cache.values().stream()
                .anyMatch(user -> email.equalsIgnoreCase(user.getEmail()));
    }

    @Override
    public List<User> findAll() {
        return customUserRepository.findAll();
    }
}
