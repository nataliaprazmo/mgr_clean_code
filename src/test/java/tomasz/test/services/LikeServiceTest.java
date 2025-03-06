package tomasz.test.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tomasz.test.repositories.LikeRepository;
import tomasz.test.services.impl.LikeServiceImpl;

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

  @Test
  void whenToggleLike_thenSaveLike() {
    // Add test implementation
  }
}
