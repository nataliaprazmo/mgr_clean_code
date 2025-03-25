package tomasz.test.models.factories;

import tomasz.test.models.user.User;

//start L1 Factory 1
//Interfejs fabryki dla tworzenia różnych typów użytkowników
//Wykorzystanie wzorca Factory Method do separacji logiki tworzenia użytkowników
//Używane przez: StandardUserFactory, AdminUserFactory w RegisterController, UserController i DataInitializer
public interface UserFactory {
    User createUser(String username, String email, String password);
}
// Koniec, L1 Factory 1
