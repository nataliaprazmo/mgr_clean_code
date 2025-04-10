package tomasz.test.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tomasz.test.memento.PostMemento;
import tomasz.test.models.post.Post;
import tomasz.test.services.PostService;
import tomasz.test.services.StateRestorer;
import tomasz.test.services.TagUpdateService;

// t7 zasady2: Standardowa implementacja przywracania stanu posta
@Component
@RequiredArgsConstructor
public class StandardStateRestorer implements StateRestorer {

  private final PostService postService;
  private final TagUpdateService tagUpdateService;

  @Override
  public void restoreState(Post post, PostMemento memento) {
    post.setTitle(memento.getTitle());
    post.setContent(memento.getContent());
    post.setCategory(memento.getCategory());
    post.setStatus(memento.getStatus());

    postService.save(post);

    tagUpdateService.handleTagsUpdate(post.getId(), memento.getTagNames());
  }
}
// end t7 zasady2
