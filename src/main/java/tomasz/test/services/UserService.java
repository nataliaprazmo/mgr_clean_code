package tomasz.test.services;

import tomasz.test.models.user.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    User registerUser(User user);

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    User saveUser(User user);

    List<User> findAll();

    Optional<User> findById(Long userId);

    boolean toggleRole(Long userId, String role);

    void deleteUser(Long userId);

    long count();
}