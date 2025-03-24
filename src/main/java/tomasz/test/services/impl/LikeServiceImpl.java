package tomasz.test.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tomasz.test.models.Like;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;
import tomasz.test.repositories.LikeRepository;
import tomasz.test.services.LikeService;
import tomasz.test.services.PostService;
import tomasz.test.services.UserService;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {
    private final LikeRepository likeRepository;
    private final PostService postService;
    private final UserService userService;

//  L1 builer changes
//  @Override
//  @Transactional
//  public Like toggleLike(Long postId, Long userId, boolean isLike) {
//    Post post = postService.findById(postId)
//        .orElseThrow(() -> new RuntimeException("Post not found"));
//
//    // Change this to use authentication.getName() from the controller
//    User user = userService.findById(userId)
//        .orElseThrow(() -> new RuntimeException("User not found"));
//
//    Optional<Like> existingLike = findByPostAndUser(postId, userId);
//
//    if (existingLike.isPresent()) {
//      Like like = existingLike.get();
//      if (like.isLike() == isLike) {
//        likeRepository.delete(like);
//        return null;
//      }
//      like.setLike(isLike);
//      return likeRepository.save(like);
//    }
//
//    Like newLike = Like.builder()
//        .post(post)
//        .user(user)
//        .isLike(isLike)
//        .build();
//    return likeRepository.save(newLike);
//  }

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
