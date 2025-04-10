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

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {
    private final LikeRepository likeRepository;
    private final LikeValidationService likeValidationService;

    @Override
    @Transactional
    public Like toggleLike(Like like) {
        Post post = like.getPost();
        User user = like.getUser();
        boolean isLike = like.isLike();

        likeValidationService.validateLike(like);

        Optional<Like> existingLike = likeValidationService.findExistingLike(post.getId(), user.getId());

        if (existingLike.isPresent()) {
            Like existingLikeObj = existingLike.get();
            if (existingLikeObj.isLike() == isLike) {
                likeRepository.delete(existingLikeObj);
                return null;
            } else {
                existingLikeObj.setLike(isLike);
                return likeRepository.save(existingLikeObj);
            }
        }

        return likeRepository.save(like);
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
