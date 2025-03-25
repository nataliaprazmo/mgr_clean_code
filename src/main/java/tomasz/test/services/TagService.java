package tomasz.test.services;

import tomasz.test.models.post.Post;
import tomasz.test.models.tags.Tag;
import tomasz.test.models.tags.TagComponent;
import tomasz.test.models.tags.TagGroup;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface TagService {
    TagComponent createTag(String name);

    TagGroup createTagGroup(String name, String description);

    void addTagToGroup(Long tagId, Long groupId);

    void removeTagFromGroup(Long tagId, Long groupId);

    void deleteTag(Long tagId);

    List<TagComponent> getAllTags();

    Map<String, Tag> getAllTagsNames();

    List<TagComponent> searchTags(String query);

    TagComponent getTagById(Long tagId);

    Set<Tag> getTagsForPost(Long postId);

    void addTagToPost(Long postId, Long tagId);

    void removeTagFromPost(Long postId, Long tagId);

    List<Post> getPostsByTag(Long tagId);

    //    usage L3 flyweight
    Set<Tag> getOrCreateTags(Set<String> tagNames);

    void initializeTagPool();

    int getTagPoolSize();
}
