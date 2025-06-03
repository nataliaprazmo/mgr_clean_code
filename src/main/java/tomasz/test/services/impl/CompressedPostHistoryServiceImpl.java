package tomasz.test.services.impl;

import org.springframework.stereotype.Service;
import tomasz.test.memento.PostMemento;
import tomasz.test.services.MementoManager;
import tomasz.test.services.PostService;
import tomasz.test.services.TagUpdateService;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.GZIPOutputStream;

//t8 zasady1 - Compressed post history implementation
@Service
public class CompressedPostHistoryServiceImpl extends PostHistoryServiceImpl {

    public CompressedPostHistoryServiceImpl(PostService postService,
                                            TagUpdateService tagUpdateService,
                                            MementoManager mementoManager) {
        super(postService, tagUpdateService, mementoManager);
    }

    @Override
    protected void saveMemento(Long postId, PostMemento memento) {
        try {
            // Compress memento before storing
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try (ObjectOutputStream oos = new ObjectOutputStream(new GZIPOutputStream(baos))) {
                oos.writeObject(memento);
            }

            // Store compressed data (in real implementation, this would be stored in a
            // database or file)
            // For this example, we'll still use the map but imagine the compressed data is
            // stored
            postHistory.computeIfAbsent(postId, k -> new ArrayList<>()).add(memento);

        } catch (IOException e) {
            // Fallback to standard storage
            super.saveMemento(postId, memento);
        }
    }

    @Override
    protected PostMemento loadMemento(List<PostMemento> history, int versionIndex) {
        try {
            // In real implementation, this would decompress the data from storage
            // For this example, we're just returning the memento directly
            return history.get(versionIndex);

            // Actual decompression would look like:
            /*
             * byte[] compressedData = ...; // Get from storage
             * ByteArrayInputStream bais = new ByteArrayInputStream(compressedData);
             * try (ObjectInputStream ois = new ObjectInputStream(new
             * GZIPInputStream(bais))) {
             * return (PostMemento) ois.readObject();
             * }
             */
        } catch (Exception e) {
            // Fallback to standard retrieval
            return super.loadMemento(history, versionIndex);
        }
    }
}
// end t8 zasady1
