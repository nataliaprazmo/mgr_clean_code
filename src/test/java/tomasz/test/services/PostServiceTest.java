package tomasz.test.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import tomasz.test.exceptions.PostException;
import tomasz.test.models.post.Post;
import tomasz.test.models.post.PostStatus;
import tomasz.test.models.tags.Tag;
import tomasz.test.models.user.User;
import tomasz.test.repositories.postRepository.PostRepository;
import tomasz.test.services.impl.PostServiceImpl;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private TagService tagService;

    @InjectMocks
    private PostServiceImpl postService;

    private Post testPost;
    private User testUser;
    private Set<Tag> testTags;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");

        testPost = new Post();
        testPost.setId(1L);
        testPost.setTitle("Test Post");
        testPost.setContent("Test Content");
        testPost.setAuthor(testUser);
        testPost.setStatus(PostStatus.PUBLISHED);
        testPost.setCreatedAt(LocalDateTime.now());

        Tag tag1 = new Tag();
        tag1.setId(1L);
        tag1.setName("java");

        Tag tag2 = new Tag();
        tag2.setId(2L);
        tag2.setName("spring");

        testTags = new HashSet<>(Arrays.asList(tag1, tag2));
    }

    @Test
    void findById_shouldReturnPost_whenPostExists() {
        // Arrange
        when(postRepository.findById(1L)).thenReturn(Optional.of(testPost));

        // Act
        Optional<Post> result = postService.findById(1L);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(testPost.getId(), result.get().getId());
        assertEquals(testPost.getTitle(), result.get().getTitle());
        verify(postRepository, times(1)).findById(1L);
    }

    @Test
    void findRecentPosts_shouldReturnOrderedPosts() {
        // Arrange
        List<Post> posts = Arrays.asList(testPost);
        PageRequest pageRequest = PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "createdAt"));
        when(postRepository.findAll(pageRequest)).thenReturn(new PageImpl<>(posts));

        // Act
        List<Post> result = postService.findRecentPosts(5);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testPost.getId(), result.get(0).getId());
        verify(postRepository, times(1)).findAll(pageRequest);
    }

    @Test
    void addTagsToPost_shouldAddTagsToPost() {
        // Arrange
        Set<String> tagNames = Set.of("java", "spring");
        when(postRepository.findById(1L)).thenReturn(Optional.of(testPost));
        when(tagService.getOrCreateTags(tagNames)).thenReturn(testTags);
        when(postRepository.save(any(Post.class))).thenReturn(testPost);

        // Act
        Post result = postService.addTagsToPost(1L, tagNames);

        // Assert
        assertNotNull(result);
        verify(postRepository, times(1)).findById(1L);
        verify(tagService, times(1)).getOrCreateTags(tagNames);
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    void updatePostTags_shouldUpdatePostTags() {
        // Arrange
        Set<String> newTagNames = Set.of("updated", "tags");
        testPost.getTags().addAll(testTags);
        
        Post updatedPost = new Post();
        updatedPost.setId(1L);
        updatedPost.setTitle("Test Post");
        
        when(postRepository.findById(1L)).thenReturn(Optional.of(testPost));
        when(tagService.getOrCreateTags(newTagNames)).thenReturn(new HashSet<>());
        when(postRepository.save(any(Post.class))).thenReturn(updatedPost);

        // Act
        Post result = postService.updatePostTags(1L, newTagNames);

        // Assert
        assertNotNull(result);
        verify(postRepository, times(2)).findById(1L); // Called once in updatePostTags and once in addTagsToPost
        verify(tagService, times(1)).getOrCreateTags(newTagNames);
    }

    @Test
    void findByUserAndStatus_shouldReturnUserPosts() {
        // Arrange
        List<Post> userPosts = Collections.singletonList(testPost);
        when(postRepository.findByAuthorAndStatus(testUser, PostStatus.PUBLISHED)).thenReturn(userPosts);

        // Act
        List<Post> result = postService.findByUserAndStatus(testUser, PostStatus.PUBLISHED);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testPost.getId(), result.get(0).getId());
        verify(postRepository, times(1)).findByAuthorAndStatus(testUser, PostStatus.PUBLISHED);
    }
}
