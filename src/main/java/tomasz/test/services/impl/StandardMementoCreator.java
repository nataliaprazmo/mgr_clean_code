package tomasz.test.services.impl;

import org.springframework.stereotype.Component;
import tomasz.test.memento.PostMemento;
import tomasz.test.models.post.Post;
import tomasz.test.models.tag.Tag;
import tomasz.test.services.MementoCreator;

import java.util.Set;
import java.util.stream.Collectors;

// t7 zasady2: Standardowa implementacja tworzenia memento
@Component
public class StandardMementoCreator implements MementoCreator {

  @Override
  public PostMemento createMemento(Post post, String username) {
    Set<String> tagNames = post.getTags().stream()
        .map(Tag::getName)
        .collect(Collectors.toSet());

    return new PostMemento(
        post.getId(),
        post.getTitle(),
        post.getContent(),
        post.getCategory(),
        tagNames,
        post.getStatus(),
        username);
  }
}
// end t7 zasady2
