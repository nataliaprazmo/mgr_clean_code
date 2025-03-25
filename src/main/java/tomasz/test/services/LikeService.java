package tomasz.test.services;

import tomasz.test.models.Like;

import java.util.Optional;

public interface LikeService {
    //  edited for L1 builder
//  Like toggleLike(Long postId, Long userId, boolean isLike);
    Like toggleLike(Like like);

    Optional<Like> findByPostAndUser(Long postId, Long userId);

    void deleteLike(Like like);
}
