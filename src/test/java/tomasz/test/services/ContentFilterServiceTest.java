package tomasz.test.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tomasz.test.interpreter.Context;
import tomasz.test.interpreter.expressions.Expression;
import tomasz.test.interpreter.query.QueryParser;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;
import tomasz.test.repositories.post.PostRepository;
import tomasz.test.services.impl.ContentFilterServiceImpl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContentFilterServiceTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private QueryParser queryParser;

    @Mock
    private Expression expression;

    @InjectMocks
    private ContentFilterServiceImpl contentFilterService;

    private User user;
    private List<Post> posts;
    private Post post1;
    private Post post2;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setContentFilterQuery("title:test");

        post1 = new Post();
        post1.setId(1L);
        post1.setTitle("Test Post 1");

        post2 = new Post();
        post2.setId(2L);
        post2.setTitle("Another Post");

        posts = Arrays.asList(post1, post2);
    }

    @Test
    void whenUserHasNoFilterQuery_thenReturnAllPosts() {
        // Arrange
        user.setContentFilterQuery(null);

        // Act
        List<Post> result = contentFilterService.getFilteredPosts(user, posts);

        // Assert
        assertEquals(2, result.size());
        assertEquals(posts, result);
        verifyNoInteractions(queryParser);
    }

    @Test
    void whenUserHasEmptyFilterQuery_thenReturnAllPosts() {
        // Arrange
        user.setContentFilterQuery("");

        // Act
        List<Post> result = contentFilterService.getFilteredPosts(user, posts);

        // Assert
        assertEquals(2, result.size());
        assertEquals(posts, result);
        verifyNoInteractions(queryParser);
    }

    @Test
    void whenUserIsNull_thenReturnAllPosts() {
        // Act
        List<Post> result = contentFilterService.getFilteredPosts(null, posts);

        // Assert
        assertEquals(2, result.size());
        assertEquals(posts, result);
        verifyNoInteractions(queryParser);
    }

    @Test
    void whenFilterQueryMatchesPost_thenReturnFilteredPosts() {
        // Arrange
        when(queryParser.parse(anyString())).thenReturn(expression);
        when(expression.interpret(any(Context.class))).thenReturn(List.of(post1), new ArrayList<>());

        // Act
        List<Post> result = contentFilterService.getFilteredPosts(user, posts);

        // Assert
        assertEquals(1, result.size());
        assertEquals(post1, result.get(0));
        verify(queryParser).parse("title:test");
        verify(expression, times(2)).interpret(any(Context.class));
    }

    @Test
    void whenQueryParserThrowsException_thenReturnAllPosts() {
        // Arrange
        when(queryParser.parse(anyString())).thenThrow(new RuntimeException("Invalid query"));

        // Act
        List<Post> result = contentFilterService.getFilteredPosts(user, posts);

        // Assert
        assertEquals(2, result.size());
        assertEquals(posts, result);
        verify(queryParser).parse("title:test");
    }
}
