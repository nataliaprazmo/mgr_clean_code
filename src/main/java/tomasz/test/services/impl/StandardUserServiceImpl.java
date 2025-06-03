package tomasz.test.services.impl;

import org.springframework.context.annotation.Primary;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tomasz.test.repositories.user.UserRepository;
import tomasz.test.services.PasswordService;
import tomasz.test.services.UserInitializer;
import tomasz.test.services.UserRoleService;
import tomasz.test.services.UserValidator;

import java.util.List;

//t8 zasady1 - Concrete implementation of the base UserServiceImpl
@Service
@Primary // Mark as the primary implementation to be injected by default
public class StandardUserServiceImpl extends UserServiceImpl {

    public StandardUserServiceImpl(UserRepository userRepository, PasswordService passwordService,
                                   UserRoleService userRoleService, List<UserValidator> validatorBeans,
                                   UserInitializer userInitializer, PasswordEncoder passwordEncoder) {
        super(userRepository, passwordService, userRoleService, validatorBeans, userInitializer, passwordEncoder);
    }

    // Uses all the default behavior from the parent class
}
// end t8 zasady1
