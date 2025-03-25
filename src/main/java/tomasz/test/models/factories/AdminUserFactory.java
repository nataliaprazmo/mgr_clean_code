package tomasz.test.models.factories;

import tomasz.test.models.user.User;

import java.util.HashSet;

//start L1 Factory 3
//Konkretna implementacja fabryki dla administratorów
//Implementacja wzorca Factory Method tworząca użytkownika z rolami ROLE_ADMIN i ROLE_USER
//Używane w: DataInitializer
public class AdminUserFactory implements UserFactory {

    @Override
    public User createUser(String username, String email, String password) {
        User user = User.builder()
                .username(username)
                .email(email)
                .password(password)
                .roles(new HashSet<>())
                .build();
        user.getRoles().add("ROLE_ADMIN");
        user.getRoles().add("ROLE_USER");
        return user;
    }
}
// Koniec, L1 Factory 3
