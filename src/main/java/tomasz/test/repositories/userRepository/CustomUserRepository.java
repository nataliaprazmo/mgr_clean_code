package tomasz.test.repositories.userRepository;

import tomasz.test.models.user.User;

import java.util.List;
import java.util.Optional;

public interface CustomUserRepository {
    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    List<User> findAll();
}
