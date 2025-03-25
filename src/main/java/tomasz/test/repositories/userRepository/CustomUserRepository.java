package tomasz.test.repositories.userRepository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tomasz.test.models.user.User;

import java.util.Optional;

@Repository
public interface CustomUserRepository extends JpaRepository<User, Long> {

    /**
     * Find a user by username
     */
    Optional<User> findByUsername(String username);

    /**
     * Check if a user exists with the given username
     */
    boolean existsByUsername(String username);

    /**
     * Find a user by email
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if a user exists with the given email
     */
    boolean existsByEmail(String email);
}
