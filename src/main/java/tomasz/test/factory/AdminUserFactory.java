package tomasz.test.factory;

import tomasz.test.models.user.User;

import java.util.HashSet;

//start L1 Factory 3
//Konkretna implementacja fabryki dla administratorów
//Implementacja wzorca Factory Method tworząca użytkownika z rolami ROLE_ADMIN i ROLE_USER
//Używane w: DataInitializer
public class AdminUserFactory implements UserFactory {
    // Stałe dla ról zamiast magicznych ciągów
    private static final String ADMIN_ROLE = "ROLE_ADMIN";
    private static final String USER_ROLE = "ROLE_USER";

//    public User createUser(String username, String email, String password) {
//        User user = User.builder()
//                .username(username)
//                .email(email)
//                .password(password)
//                .roles(new HashSet<>())
//                .build();
//        user.getRoles().add("ROLE_ADMIN");
//        user.getRoles().add("ROLE_USER");
//        return user;
//    }

    // T9 jeden poziom abstrakcji top to bottom
    // L1 - najwyższy poziom abstrakcji: tworzenie użytkownika (biznesowa logika)
    // wydzielenie różnych funkcjonalności do funkcji
    @Override
    public User createUser(String username, String email, String password) {
        User user = createBaseUser(username, email, password);
        addAdminRoles(user);
        return user;
    }

    // L2 - średni poziom abstrakcji
    // T9 jedna rola funkcji
    private User createBaseUser(String username, String email, String password) {
        return User.builder()
                .username(username)
                .email(email)
                .password(password)
                .roles(new HashSet<>())
                .build();
    }

    // L2 - średni poziom abstrakcji
    // T9 jedna rola funkcji
    private void addAdminRoles(User user) {
        user.getRoles().add(ADMIN_ROLE);
        user.getRoles().add(USER_ROLE);
    }
}
// Koniec, L1 Factory 3
