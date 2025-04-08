package tomasz.test.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tomasz.test.models.Like;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;
import tomasz.test.repositories.like.LikeRepository;
import tomasz.test.services.LikeService;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {
    private final LikeRepository likeRepository;

    //  L1 builer changes
    @Override
    @Transactional
    public Like toggleLike(Like like) {
        Post post = like.getPost();
        User user = like.getUser();
        boolean isLike = like.isLike();

        if (post == null || user == null) {
            throw new RuntimeException("Post and User must be provided");
        }

        Optional<Like> existingLike = findByPostAndUser(post.getId(), user.getId());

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
        return likeRepository.findByPostIdAndUserId(postId, userId);
    }

    @Override
    public void deleteLike(Like like) {
        likeRepository.delete(like);
    }
}
