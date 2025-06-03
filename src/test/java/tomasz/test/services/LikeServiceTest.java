package tomasz.test.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tomasz.test.models.Like;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;
import tomasz.test.repositories.like.LikeRepository;
import tomasz.test.services.impl.LikeServiceImpl;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LikeServiceTest {
    @Mock
    private LikeRepository likeRepository;
    @Mock
    private PostService postService;
    @Mock
    private UserService userService;

    @InjectMocks
    private LikeServiceImpl likeService;

    private Post post;
    private User user;
    private Like newLike;
    private Like existingLike;

    @BeforeEach
    void setUp() {
        post = new Post();
        post.setId(1L);

        user = new User();
        user.setId(1L);

        newLike = new Like();
        newLike.setPost(post);
        newLike.setUser(user);
        newLike.setLike(true);

        existingLike = new Like();
        existingLike.setPost(post);
        existingLike.setUser(user);
        existingLike.setLike(true);
    }

    @Test
    void whenToggleLike_withNoExistingLike_thenSaveNewLike() {
        // Arrange
        when(likeRepository.findByPostIdAndUserId(post.getId(), user.getId())).thenReturn(Optional.empty());
        when(likeRepository.save(any(Like.class))).thenReturn(newLike);

        // Act
        Like result = likeService.toggleLike(newLike);

        // Assert
        assertNotNull(result);
        assertTrue(result.isLike());
        verify(likeRepository).findByPostIdAndUserId(post.getId(), user.getId());
        verify(likeRepository).save(newLike);
    }

    @Test
    void whenToggleLike_withExistingLikeDifferentType_thenUpdateLike() {
        // Arrange
        existingLike.setLike(false);
        when(likeRepository.findByPostIdAndUserId(post.getId(), user.getId())).thenReturn(Optional.of(existingLike));
        when(likeRepository.save(existingLike)).thenReturn(existingLike);

        // Act
        Like result = likeService.toggleLike(newLike);

        // Assert
        assertNotNull(result);
        assertTrue(result.isLike());
        verify(likeRepository).findByPostIdAndUserId(post.getId(), user.getId());
        verify(likeRepository).save(existingLike);
    }

    @Test
    void whenToggleLike_withExistingSameTypeLike_thenDeleteLike() {
        // Arrange
        when(likeRepository.findByPostIdAndUserId(post.getId(), user.getId())).thenReturn(Optional.of(existingLike));
        doNothing().when(likeRepository).delete(existingLike);

        // Act
        Like result = likeService.toggleLike(newLike);

        // Assert
        assertNull(result);
        verify(likeRepository).findByPostIdAndUserId(post.getId(), user.getId());
        verify(likeRepository).delete(existingLike);
        verify(likeRepository, never()).save(any(Like.class));
    }

    @Test
    void whenFindByPostAndUser_thenReturnLike() {
        // Arrange
        when(likeRepository.findByPostIdAndUserId(post.getId(), user.getId())).thenReturn(Optional.of(existingLike));

        // Act
        Optional<Like> result = likeService.findByPostAndUser(post.getId(), user.getId());

        // Assert
        assertTrue(result.isPresent());
        assertEquals(existingLike, result.get());
        verify(likeRepository).findByPostIdAndUserId(post.getId(), user.getId());
    }

    @Test
    void whenDeleteLike_thenCallRepository() {
        // Arrange
        doNothing().when(likeRepository).delete(existingLike);

        // Act
        likeService.deleteLike(existingLike);

        // Assert
        verify(likeRepository).delete(existingLike);
    }
}
