package tomasz.test.repositories.userRepository;

import tomasz.test.models.user.User;
import tomasz.test.models.user.UserCollection;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

public class UserCacheProxy implements CustomUserRepository {
    private final CustomUserRepository customUserRepository;
    private final HashMap<Long, User> cache = new HashMap<>();

    public UserCacheProxy(CustomUserRepository customUserRepository) {
        this.customUserRepository = customUserRepository;
        refreshCache();
    }
    
    private void refreshCache() {
        cache.clear();
        List<User> users = customUserRepository.findAll();
        // L4 start usage
        UserCollection userCollection = new UserCollection(users);
        Iterator<User> iterator = userCollection.createIterator();
        while (iterator.hasNext()) {
            User user = iterator.next();
            cache.put(user.getId(), user);
        }
    }
    
    private void updateCacheEntry(User user) {
        if (user != null && user.getId() != null) {
            cache.put(user.getId(), user);
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        // Try cache first
        Optional<User> cachedUser = cache.values().stream()
                .filter(user -> username.equals(user.getUsername()))
                .findFirst();
        
        // If not in cache, check repository and update cache if found
        if (cachedUser.isEmpty()) {
            Optional<User> repositoryUser = customUserRepository.findByUsername(username);
            repositoryUser.ifPresent(this::updateCacheEntry);
            return repositoryUser;
        }
        
        return cachedUser;
    }

    @Override
    public Optional<User> findByEmail(String email) {
        // Try cache first
        Optional<User> cachedUser = cache.values().stream()
                .filter(user -> email.equalsIgnoreCase(user.getEmail()))
                .findFirst();
        
        // If not in cache, check repository and update cache if found
        if (cachedUser.isEmpty()) {
            Optional<User> repositoryUser = customUserRepository.findByEmail(email);
            repositoryUser.ifPresent(this::updateCacheEntry);
            return repositoryUser;
        }
        
        return cachedUser;
    }

    @Override
    public boolean existsByUsername(String username) {
        // Check cache first, then repository if not found
        boolean existsInCache = cache.values().stream()
                .anyMatch(user -> username.equals(user.getUsername()));
                
        return existsInCache || customUserRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(String email) {
        // Check cache first, then repository if not found
        boolean existsInCache = cache.values().stream()
                .anyMatch(user -> email.equalsIgnoreCase(user.getEmail()));
                
        return existsInCache || customUserRepository.existsByEmail(email);
    }

    @Override
    public List<User> findAll() {
        return customUserRepository.findAll();
    }
}
