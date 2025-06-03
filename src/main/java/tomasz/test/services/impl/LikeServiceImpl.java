package tomasz.test.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tomasz.test.models.Like;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;
import tomasz.test.repositories.like.LikeRepository;
import tomasz.test.services.LikeService;
import tomasz.test.services.LikeValidationService;
import tomasz.test.services.ReactionProcessor;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {
    private final LikeRepository likeRepository;
    private final LikeValidationService likeValidationService;

    // t7 zasady2: Lista procesorów reakcji - pozwala na rozszerzanie bez
    // modyfikacji tej klasy
    private final List<ReactionProcessor> reactionProcessors;
    // end t7 zasady2

    // t7 zasady3: Konfiguracja zachowań dla różnych typów reakcji
    private final Map<String, Boolean> reactionConfig = new ConcurrentHashMap<>();

    // t7 zasady3: Mapa funkcji obsługujących różne scenariusze reakcji
    private final Map<String, BiFunction<Like, Like, Like>> reactionHandlers = new HashMap<>();

    // t7 zasady3: Inicjalizacja domyślnych ustawień konfiguracji
    {
        // Konfiguracja dozwolonych typów reakcji
        reactionConfig.put("allowLikes", true);
        reactionConfig.put("allowDislikes", true);
        reactionConfig.put("allowMultipleReactions", false);
        reactionConfig.put("allowSelfReactions", false);
    }

    // t7 zasady3: Inicjalizacja funkcji obsługi po wstrzyknięciu zależności
    @PostConstruct
    private void initHandlers() {
        // Scenariusz: istniejąca reakcja tego samego typu (np. like → like)
        reactionHandlers.put("sameTypeExisting", (newLike, existingLike) -> {
            // Usuń istniejącą reakcję (toggle)
            likeRepository.delete(existingLike);
            return null;
        });

        // Scenariusz: istniejąca reakcja innego typu (np. like → dislike)
        reactionHandlers.put("differentTypeExisting", (newLike, existingLike) -> {
            // Zmień typ istniejącej reakcji
            existingLike.setLike(newLike.isLike());
            return likeRepository.save(existingLike);
        });

        // Scenariusz: brak istniejącej reakcji
        reactionHandlers.put("noExisting", (newLike, existingLike) -> {
            // Dodaj nową reakcję
            return likeRepository.save(newLike);
        });
    }
    // end t7 zasady3

    @Override
    @Transactional
    public Like toggleLike(Like like) {
        // t7 zasady2: Wykorzystanie abstrakcji do przetwarzania różnych typów reakcji
        boolean isLike = like.isLike();

        // Znajdź odpowiedni procesor dla danego typu reakcji
        ReactionProcessor processor = reactionProcessors.stream()
                .filter(p -> p.canProcess(isLike))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No processor found for reaction type: " + isLike));
        // t7 zasady3: Sprawdzenie czy dany typ reakcji jest dozwolony
        if (isLike && !reactionConfig.getOrDefault("allowLikes", true)) {
            throw new IllegalArgumentException("Likes are not allowed");
        }

        if (!isLike && !reactionConfig.getOrDefault("allowDislikes", true)) {
            throw new IllegalArgumentException("Dislikes are not allowed");
        }

        Post post = like.getPost();
        User user = like.getUser();

        // Sprawdzenie czy użytkownik może reagować na własne posty
        if (post.getAuthor().getId().equals(user.getId()) &&
                !reactionConfig.getOrDefault("allowSelfReactions", false)) {
            throw new IllegalArgumentException("You cannot react to your own posts");
        }
        // end t7 zasady3

        likeValidationService.validateLike(like);

        Optional<Like> existingLike = likeValidationService.findExistingLike(post.getId(), user.getId());

//        // Deleguj przetwarzanie reakcji do wybranego procesora
//        return processor.processReaction(like);
//        // end t7 zasady2
        // t7 zasady3: Wybór odpowiedniej funkcji obsługi na podstawie scenariusza
        if (existingLike.isPresent()) {
            Like existingLikeObj = existingLike.get();

            // Wybór scenariusza na podstawie istniejącego i nowego typu reakcji
            String scenario = existingLikeObj.isLike() == isLike ? "sameTypeExisting" : "differentTypeExisting";

            // Wykonanie funkcji obsługi dla wybranego scenariusza
            return reactionHandlers.get(scenario).apply(like, existingLikeObj);
        } else {
            // Brak istniejącej reakcji
            return reactionHandlers.get("noExisting").apply(like, null);
        }
        // end t7 zasady3
    }

    @Override
    public Optional<Like> findByPostAndUser(Long postId, Long userId) {
        return likeValidationService.findExistingLike(postId, userId);
    }

    @Override
    public void deleteLike(Like like) {
        likeRepository.delete(like);
    }

    // t7 zasady3: Metody do konfiguracji zachowań reakcji
    public void setReactionConfig(String key, boolean value) {
        reactionConfig.put(key, value);
    }

    public boolean getReactionConfig(String key, boolean defaultValue) {
        return reactionConfig.getOrDefault(key, defaultValue);
    }

    // Metoda do dodania lub nadpisania funkcji obsługi scenariusza
    public void setReactionHandler(String scenario, BiFunction<Like, Like, Like> handler) {
        reactionHandlers.put(scenario, handler);
    }
    // end t7 zasady3
}
