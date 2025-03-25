package tomasz.test.repositories.userRepository;

import lombok.AllArgsConstructor;
import tomasz.test.models.user.User;

import java.util.List;
import java.util.Optional;

@AllArgsConstructor
public class UserRepositoryImple implements CustomUserRepository {
    private final UserRepository userRepository;

    @Override
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }
}
