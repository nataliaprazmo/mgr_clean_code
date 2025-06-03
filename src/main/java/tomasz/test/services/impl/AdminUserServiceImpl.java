package tomasz.test.services.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tomasz.test.models.user.User;
import tomasz.test.repositories.user.UserRepository;
import tomasz.test.services.PasswordService;
import tomasz.test.services.UserRoleService;

//t8 zasady1 - Admin user service implementation
@Service
public class AdminUserServiceImpl extends UserServiceImpl {

    public AdminUserServiceImpl(UserRepository userRepository,
                                PasswordService passwordService,
                                UserRoleService userRoleService,
                                PasswordEncoder passwordEncoder) {
        super(userRepository, passwordService, userRoleService, passwordEncoder);
    }

    @Override
    protected void prepareUserBeforeRegistration(User user) {
        // For admin users, we replace the default roles with admin role
        user.getRoles().clear(); // Clear any existing roles
        user.getRoles().add("ROLE_ADMIN");
    }

    @Override
    protected void beforeUserSave(User user) {
        // Additional security checks for admin users
        // For example, ensure they have a strong password
        if (user.getPassword() != null && user.getPassword().length() < 12) {
            throw new IllegalArgumentException("Admin password must be at least 12 characters long");
        }
    }
}
// end t8 zasady1
