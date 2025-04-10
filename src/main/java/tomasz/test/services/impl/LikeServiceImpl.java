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

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {
    private final LikeRepository likeRepository;
    private final LikeValidationService likeValidationService;

    // t7 zasady2: Lista procesorów reakcji - pozwala na rozszerzanie bez
    // modyfikacji tej klasy
    private final List<ReactionProcessor> reactionProcessors;
    // end t7 zasady2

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

        // Deleguj przetwarzanie reakcji do wybranego procesora
        return processor.processReaction(like);
        // end t7 zasady2
    }

    @Override
    public Optional<Like> findByPostAndUser(Long postId, Long userId) {
        return likeValidationService.findExistingLike(postId, userId);
    }

    @Override
    public void deleteLike(Like like) {
        likeRepository.delete(like);
    }
}
