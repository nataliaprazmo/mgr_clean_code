package tomasz.test.services.impl;

import org.springframework.stereotype.Service;
import tomasz.test.memento.DetailedPostMemento;
import tomasz.test.memento.PostMemento;
import tomasz.test.models.post.Post;
import tomasz.test.services.MementoCreator;
import tomasz.test.services.MementoManager;
import tomasz.test.services.StateRestorer;

import java.time.LocalDateTime;
import java.util.Set;

//t8 zasady1 - Detailed post history implementation
@Service
public class DetailedPostHistoryServiceImpl extends PostHistoryServiceImpl {

    public DetailedPostHistoryServiceImpl(MementoManager mementoManager, MementoCreator mementoCreator, StateRestorer stateRestorer) {
        super(mementoManager, mementoCreator, stateRestorer);
    }

    @Override
    protected PostMemento createMemento(Post post, Set<String> tagNames, String username) {
        // Create a more detailed memento with additional metadata
        return new DetailedPostMemento(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getCategory(),
                tagNames,
                post.getStatus(),
                username,
                LocalDateTime.now(),
                post.getComments().size(),
                calculateDiff(post));
    }

    private String calculateDiff(Post post) {
        // In a real implementation, this would calculate the difference
        // between the current version and the previous version
        return "Simulated diff content";
    }
}
// end t8 zasady1
