package tomasz.test.services;

import tomasz.test.models.Notification;
import tomasz.test.models.user.User;

import java.util.List;
import java.util.Optional;

//t8 zasady3 - Zaktualizowany interfejs łączący segregowane interfejsy powiadomień
/**
 * Interfejs łączący wszystkie funkcjonalności związane z powiadomieniami
 * Implementacja zasady segregacji interfejsów (ISP)
 */
public interface NotificationService extends NotificationSender, NotificationReader, NotificationStateManager {
    // Interfejs ten łączy funkcjonalności segregowanych interfejsów
    // Klienci mogą zależeć tylko od interfejsów, których potrzebują
}
// end t8 zasady3
