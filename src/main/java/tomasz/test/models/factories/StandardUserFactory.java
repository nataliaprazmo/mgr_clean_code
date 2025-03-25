package tomasz.test.models.factories;

import tomasz.test.models.user.User;

import java.util.HashSet;

//start L1 Factory 2
//Konkretna implementacja fabryki dla standardowych użytkowników
//Implementacja wzorca Factory Method tworząca użytkownika z rolą ROLE_USER
//Używane w: RegisterController, UserController
public class StandardUserFactory implements UserFactory {

    @Override
    public User createUser(String username, String email, String password) {
        User user = User.builder()
                .username(username)
                .email(email)
                .password(password)
                .roles(new HashSet<>())
                .build();
        user.getRoles().add("ROLE_USER");
        return user;
    }
}
// Koniec, L1 Factory 2
