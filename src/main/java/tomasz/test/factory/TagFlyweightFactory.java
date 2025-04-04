package tomasz.test.factory;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tomasz.test.models.tag.Tag;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// start L3 flyweight
@Component
@Slf4j
public class TagFlyweightFactory {

    private final Map<String, Tag> tagPool = new ConcurrentHashMap<>();

    public synchronized Tag getTag(String name) {
        String normalizedName = name.toLowerCase().trim();

        if (tagPool.containsKey(normalizedName)) {
            return tagPool.get(normalizedName);
        }

        Tag newTag = Tag.builder()
                .name(normalizedName)
                .build();

        tagPool.put(normalizedName, newTag);
        return newTag;
    }

    public Map<String, Tag> getAllTags() {
        return new ConcurrentHashMap<>(tagPool);
    }

    public Tag addTagToPool(Tag tag) {
        if (tag == null || tag.getName() == null) {
            throw new IllegalArgumentException("Tag or tag name cannot be null");
        }

        String normalizedName = tag.getName().toLowerCase().trim();

        if (tagPool.containsKey(normalizedName)) {
            return tagPool.get(normalizedName);
        }

        tagPool.put(normalizedName, tag);
        return tag;
    }

    public int getPoolSize() {
        return tagPool.size();
    }

    public void clearPool() {
        tagPool.clear();
    }

    public void removeTag(String name) {
        String normalizedName = name.toLowerCase().trim();
        tagPool.remove(normalizedName);
    }
}
