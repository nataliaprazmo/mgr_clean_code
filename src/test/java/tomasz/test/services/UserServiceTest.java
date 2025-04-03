package tomasz.test.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import tomasz.test.exceptions.UserException;
import tomasz.test.models.user.User;
import tomasz.test.repositories.userRepository.UserRepository;
import tomasz.test.services.impl.UserServiceImpl;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;
    private User adminUser;
    private List<User> allUsers;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPassword("password");
        user.setRoles(new HashSet<>(Set.of("ROLE_USER")));

        adminUser = new User();
        adminUser.setId(2L);
        adminUser.setUsername("admin");
        adminUser.setEmail("admin@example.com");
        adminUser.setPassword("adminpass");
        adminUser.setRoles(new HashSet<>(Set.of("ROLE_USER", "ROLE_ADMIN")));

        allUsers = Arrays.asList(user, adminUser);
    }

    @Test
    void whenRegisterUser_thenSaveUser() {
        // Arrange
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);

        // Act
        User result = userService.registerUser(user);

        // Assert
        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        verify(userRepository).existsByUsername("testuser");
        verify(userRepository).existsByEmail("test@example.com");
        verify(passwordEncoder).encode("password");
        verify(userRepository).save(user);
    }

    @Test
    void whenRegisterUserWithExistingUsername_thenThrowException() {
        // Arrange
        when(userRepository.existsByUsername("testuser")).thenReturn(true);

        // Act & Assert
        assertThrows(UserException.class, () -> userService.registerUser(user));
        verify(userRepository).existsByUsername("testuser");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void whenToggleRole_thenAddOrRemoveRole() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        // Act - Add role
        boolean added = userService.toggleRole(1L, "ROLE_EDITOR");

        // Assert
        assertTrue(added);
        assertTrue(user.getRoles().contains("ROLE_EDITOR"));
        verify(userRepository).findById(1L);
        verify(userRepository).save(user);

        // Act - Remove role
        boolean removed = userService.toggleRole(1L, "ROLE_EDITOR");

        // Assert
        assertFalse(removed);
        assertFalse(user.getRoles().contains("ROLE_EDITOR"));
    }

    @Test
    void whenDeleteLastAdmin_thenThrowException() {
        // Arrange
        when(userRepository.findById(2L)).thenReturn(Optional.of(adminUser));
        when(userRepository.findAll()).thenReturn(allUsers);

        // Act & Assert
        assertThrows(UserException.class, () -> userService.deleteUser(2L));
        verify(userRepository).findById(2L);
        verify(userRepository).findAll();
        verify(userRepository, never()).delete(any(User.class));
    }

    @Test
    void whenFindByUsername_thenReturnUser() {
        // Arrange
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));

        // Act
        Optional<User> result = userService.findByUsername("testuser");

        // Assert
        assertTrue(result.isPresent());
        assertEquals("testuser", result.get().getUsername());
        verify(userRepository).findByUsername("testuser");
    }
}
