package tomasz.test.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import tomasz.test.models.Post;
import tomasz.test.repositories.PostRepository;
import tomasz.test.services.PostService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {
  private final PostRepository postRepository;

  @Override
  public List<Post> findAll() {
    return postRepository.findAll();
  }

  @Override
  public Optional<Post> findById(Long id) {
    return postRepository.findById(id);
  }

  @Override
  public Post save(Post post) {
    return postRepository.save(post);
  }

  @Override
  public void deleteById(Long id) {
    postRepository.deleteById(id);
  }

  @Override
  public List<Post> findByCategory(Long categoryId) {
    return postRepository.findByCategoryId(categoryId);
  }

  @Override
  public List<Post> findRecentPosts(int limit) {
    return postRepository.findAll(
        PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt"))).getContent();
  }

  @Override
  public long count() {
    return postRepository.count();
  }
}
