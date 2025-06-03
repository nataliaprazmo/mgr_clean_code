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
import tomasz.test.services.LikeValidationService;
import tomasz.test.services.ReactionProcessor;
import tomasz.test.services.impl.LikeServiceImpl;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class LikeServiceTest {
    @Mock
    private LikeRepository likeRepository;
    @Mock
    private PostService postService;
    @Mock
    private UserService userService;
    @Mock
    private LikeValidationService likeValidationService;
    @Mock
    private ReactionProcessor reactionProcessor;    private LikeServiceImpl likeService;

    private Post post1;
    private Post post2;
    private User user;
    private Like newLike;
    private Like existingLike;    @BeforeEach
    void setUp() {
        // Set up the reaction processor mock with lenient stubbing
        lenient().when(reactionProcessor.canProcess(anyBoolean())).thenReturn(true);
        
        List<ReactionProcessor> reactionProcessors = Arrays.asList(reactionProcessor);
        likeService = new LikeServiceImpl(likeRepository, likeValidationService, reactionProcessors);
        
        // Initialize the reaction handlers manually since @PostConstruct won't be called
        try {
            Method initHandlers = LikeServiceImpl.class.getDeclaredMethod("initHandlers");
            initHandlers.setAccessible(true);
            initHandlers.invoke(likeService);
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize handlers", e);
        }
        
        user = new User();
        user.setId(1L);
        user.setUsername("testuser");

        User author = new User();
        author.setId(2L);
        author.setUsername("author");

        post1 = new Post();
        post1.setId(1L);
        post1.setTitle("Test Post 1");
        post1.setAuthor(author);

        post2 = new Post();
        post2.setId(2L);
        post2.setTitle("Another Post");
        post2.setAuthor(author);

        newLike = new Like();
        newLike.setPost(post1);
        newLike.setUser(user);
        newLike.setLike(true);

        existingLike = new Like();
        existingLike.setPost(post1);
        existingLike.setUser(user);
        existingLike.setLike(true);
    }@Test
    void whenToggleLike_withNoExistingLike_thenSaveNewLike() {
        // Arrange
        when(likeValidationService.findExistingLike(post1.getId(), user.getId())).thenReturn(Optional.empty());
        when(likeRepository.save(any(Like.class))).thenReturn(newLike);

        // Act
        Like result = likeService.toggleLike(newLike);

        // Assert
        assertNotNull(result);
        assertTrue(result.isLike());
        verify(likeValidationService).findExistingLike(post1.getId(), user.getId());
        verify(likeRepository).save(newLike);
    }    @Test
    void whenToggleLike_withExistingLikeDifferentType_thenUpdateLike() {
        // Arrange
        existingLike.setLike(false);
        when(likeValidationService.findExistingLike(post1.getId(), user.getId())).thenReturn(Optional.of(existingLike));
        when(likeRepository.save(existingLike)).thenReturn(existingLike);

        // Act
        Like result = likeService.toggleLike(newLike);

        // Assert
        assertNotNull(result);
        assertTrue(result.isLike());
        verify(likeValidationService).findExistingLike(post1.getId(), user.getId());
        verify(likeRepository).save(existingLike);
    }    @Test
    void whenToggleLike_withExistingSameTypeLike_thenDeleteLike() {
        // Arrange
        when(likeValidationService.findExistingLike(post1.getId(), user.getId())).thenReturn(Optional.of(existingLike));
        doNothing().when(likeRepository).delete(existingLike);

        // Act
        Like result = likeService.toggleLike(newLike);

        // Assert
        assertNull(result);
        verify(likeValidationService).findExistingLike(post1.getId(), user.getId());
        verify(likeRepository).delete(existingLike);
        verify(likeRepository, never()).save(any(Like.class));    }

    @Test
    void whenFindByPostAndUser_thenReturnLike() {
        // Arrange
        when(likeValidationService.findExistingLike(post1.getId(), user.getId())).thenReturn(Optional.of(existingLike));

        // Act
        Optional<Like> result = likeService.findByPostAndUser(post1.getId(), user.getId());

        // Assert
        assertTrue(result.isPresent());
        assertEquals(existingLike, result.get());
        verify(likeValidationService).findExistingLike(post1.getId(), user.getId());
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
