package tomasz.test.factory;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import tomasz.test.exceptions.CustomException;
import tomasz.test.models.tag.Tag;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// start L3 flyweight
@Component
@Slf4j
public class TagFlyweightFactory {

    private final Map<String, Tag> tagPool = new ConcurrentHashMap<>();

//    public synchronized Tag getTag(String name) {
//        String normalizedName = name.toLowerCase().trim();
//
//        if (tagPool.containsKey(normalizedName)) {
//            return tagPool.get(normalizedName);
//        }
//
//        Tag newTag = Tag.builder()
//                .name(normalizedName)
//                .build();
//
//        tagPool.put(normalizedName, newTag);
//        return newTag;
//    }

    // wydzielenie różnych funkcjonalności do funkcji
    public synchronized Tag getTag(String name) {
        String normalizedName = normalizeName(name);

        if (tagExists(normalizedName)) {
            return retrieveExistingTag(normalizedName);
        }

        return createAndStoreTag(normalizedName);
    }

    // T9 jedna rola funkcji
    private String normalizeName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Tag name cannot be null");
        }
        return name.toLowerCase().trim();
    }

    // T9 jedna rola funkcji
    private boolean tagExists(String normalizedName) {
        return tagPool.containsKey(normalizedName);
    }

    // T9 jedna rola funkcji
    private Tag retrieveExistingTag(String normalizedName) {
        return tagPool.get(normalizedName);
    }

    // T9 jedna rola funkcji
    private Tag createAndStoreTag(String normalizedName) {
        Tag newTag = buildTag(normalizedName);
        tagPool.put(normalizedName, newTag);
        return newTag;
    }

    // T9 jedna rola funkcji
    private Tag buildTag(String name) {
        return Tag.builder()
                .name(name)
                .build();
    }

    public Map<String, Tag> getAllTags() {
        return new ConcurrentHashMap<>(tagPool);
    }

    public Tag addTagToPool(Tag tag) {
        validateTag(tag);

        String normalizedName = normalizeName(tag.getName());

        if (tagExists(normalizedName)) {
            return retrieveExistingTag(normalizedName);
        }

        tagPool.put(normalizedName, tag);
        return tag;
    }

    private void validateTag(Tag tag) {
        if (tag == null || tag.getName() == null) {
            throw new CustomException("Tag or tag name cannot be null", HttpStatus.BAD_REQUEST);
        }
    }

    public int getPoolSize() {
        return tagPool.size();
    }

    public void clearPool() {
        tagPool.clear();
    }

    public void removeTag(String name) {
        String normalizedName = normalizeName(name);
        tagPool.remove(normalizedName);
    }
}
