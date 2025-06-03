package tomasz.test.services;

import tomasz.test.models.post.Post;
import tomasz.test.models.enums.PostStatus;
import tomasz.test.models.user.User;

import java.util.List;
import java.util.Optional;
import java.util.Set;

//t8 zasady3 - Zaktualizowany interfejs łączący segregowane interfejsy postów
/**
 * Interfejs łączący wszystkie funkcjonalności związane z postami
 * Implementacja zasady segregacji interfejsów (ISP)
 */
public interface PostService extends PostReader, PostWriter, PostTagManager {
    // Interfejs ten łączy funkcjonalności segregowanych interfejsów
    // Klienci mogą zależeć tylko od interfejsów, których potrzebują
}
// end t8 zasady3