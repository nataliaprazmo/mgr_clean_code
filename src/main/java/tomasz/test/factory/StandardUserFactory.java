package tomasz.test.factory;

import tomasz.test.models.user.User;

import java.util.HashSet;

//start L1 Factory 2
//Konkretna implementacja fabryki dla standardowych użytkowników
//Implementacja wzorca Factory Method tworząca użytkownika z rolą ROLE_USER
//Używane w: RegisterController, UserController
public class StandardUserFactory implements UserFactory {
    private static final String USER_ROLE = "ROLE_USER";

//    public User createUser(String username, String email, String password) {
//        User user = User.builder()
//                .username(username)
//                .email(email)
//                .password(password)
//                .roles(new HashSet<>())
//                .build();
//        user.getRoles().add("ROLE_USER");
//        return user;
//    }

    // wydzielenie różnych funkcjonalności do funkcji
    @Override
    public User createUser(String username, String email, String password) {
        User user = createBaseUser(username, email, password);
        addStandardRole(user);
        return user;
    }

    // T9 jedna rola funkcji
    private User createBaseUser(String username, String email, String password) {
        return User.builder()
                .username(username)
                .email(email)
                .password(password)
                .roles(new HashSet<>())
                .build();
    }

    // T9 jedna rola funkcji
    private void addStandardRole(User user) {
        user.getRoles().add(USER_ROLE);
    }
}
// Koniec, L1 Factory 2
