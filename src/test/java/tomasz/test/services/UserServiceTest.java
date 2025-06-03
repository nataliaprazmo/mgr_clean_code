package tomasz.test.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import tomasz.test.exceptions.UserException;
import tomasz.test.models.user.User;
import tomasz.test.repositories.user.UserRepository;
import tomasz.test.services.PasswordService;
import tomasz.test.services.UserInitializer;
import tomasz.test.services.UserRoleService;
import tomasz.test.services.UserValidator;
import tomasz.test.services.impl.StandardUserServiceImpl;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private PasswordService passwordService;

    @Mock
    private UserRoleService userRoleService;

    @Mock
    private List<UserValidator> validatorBeans;

    @Mock
    private UserInitializer userInitializer;

    private StandardUserServiceImpl userService;    private User user;
    private User adminUser;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPassword("password");
        user.setRoles(new HashSet<>(Set.of("ROLE_USER")));
        
        adminUser = new User();        adminUser.setId(2L);
        adminUser.setUsername("admin");
        adminUser.setEmail("admin@example.com");
        adminUser.setPassword("adminpass");
        adminUser.setRoles(new HashSet<>(Set.of("ROLE_USER", "ROLE_ADMIN")));

        // Set up lenient stubbing for services that might not be used in all tests
        lenient().when(passwordService.encodePasswordIfNeeded(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        lenient().when(userInitializer.initialize(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Create an empty list for validatorBeans instead of mocking the iterator
        List<UserValidator> emptyValidatorBeans = Collections.emptyList();        userService = new StandardUserServiceImpl(userRepository, passwordService, userRoleService, 
                                                  emptyValidatorBeans, userInitializer, passwordEncoder);
        
        // Initialize the validators manually since @PostConstruct won't be called
        try {
            Method initValidators = userService.getClass().getSuperclass().getDeclaredMethod("initValidators");
            initValidators.setAccessible(true);
            initValidators.invoke(userService);
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize validators", e);
        }
    }    @Test
    void whenRegisterUser_thenSaveUser() {
        // Arrange
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        lenient().when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);

        // Act
        User result = userService.registerUser(user);

        // Assert
        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        verify(userRepository).existsByUsername("testuser");
        verify(userRepository).existsByEmail("test@example.com");
        verify(userRepository).save(user);
    }@Test
    void whenRegisterUserWithExistingUsername_thenThrowException() {
        // Arrange
        when(userRepository.existsByUsername("testuser")).thenReturn(true);

        // Act & Assert
        assertThrows(UserException.class, () -> userService.registerUser(user));
        verify(userRepository).existsByUsername("testuser");
        verify(userRepository, never()).save(any(User.class));
    }@Test
    void whenToggleRole_thenAddOrRemoveRole() {
        // Arrange
        when(userRoleService.toggleRole(1L, "ROLE_EDITOR")).thenReturn(true);

        // Act - Add role
        boolean added = userService.toggleRole(1L, "ROLE_EDITOR");

        // Assert
        assertTrue(added);
        verify(userRoleService).toggleRole(1L, "ROLE_EDITOR");

        // Arrange for remove
        when(userRoleService.toggleRole(1L, "ROLE_EDITOR")).thenReturn(false);

        // Act - Remove role
        boolean removed = userService.toggleRole(1L, "ROLE_EDITOR");

        // Assert
        assertFalse(removed);
        verify(userRoleService, times(2)).toggleRole(1L, "ROLE_EDITOR");
    }    @Test
    void whenDeleteLastAdmin_thenThrowException() {
        // Arrange
        when(userRepository.findById(2L)).thenReturn(Optional.of(adminUser));
        when(userRoleService.isLastAdmin(adminUser)).thenReturn(true);

        // Act & Assert
        assertThrows(UserException.class, () -> userService.deleteUser(2L));
        verify(userRepository).findById(2L);
        verify(userRoleService).isLastAdmin(adminUser);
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
