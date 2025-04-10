package tomasz.test.services.impl;

import org.springframework.stereotype.Service;
import tomasz.test.memento.PostMemento;
import tomasz.test.services.MementoManager;

import java.util.*;

// t7 zasady1: Nowa klasa odpowiedzialna tylko za zarządzanie obiektami memento
@Service
public class MementoManagerImpl implements MementoManager {

  // Mapa przechowująca historię wersji postów
  private final Map<Long, List<PostMemento>> postHistory = new HashMap<>();

  @Override
  public void addMemento(PostMemento memento) {
    Long postId = memento.getPostId();
    postHistory.computeIfAbsent(postId, k -> new ArrayList<>()).add(memento);
  }

  @Override
  public List<PostMemento> getMementos(Long postId) {
    return postHistory.getOrDefault(postId, List.of());
  }

  @Override
  public PostMemento getMemento(Long postId, int versionIndex) {
    List<PostMemento> history = postHistory.get(postId);

    if (history == null || versionIndex < 0 || versionIndex >= history.size()) {
      return null;
    }

    return history.get(versionIndex);
  }

  @Override
  public void clearMementos(Long postId) {
    postHistory.remove(postId);
  }
}
// end t7 zasady1
