package tomasz.test.services.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tomasz.test.exceptions.TagException;
import tomasz.test.models.post.Post;
import tomasz.test.models.tags.Tag;
import tomasz.test.models.tags.TagComponent;
import tomasz.test.models.tags.TagFlyweightFactory;
import tomasz.test.models.tags.TagGroup;
import tomasz.test.repositories.TagRepository;
import tomasz.test.repositories.postRepository.CustomPostRepository;
import tomasz.test.services.TagService;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TagServiceImpl implements TagService {

    private final TagRepository tagRepository;
    private final CustomPostRepository postRepository;
    //    usage L3 flyweight
    private final TagFlyweightFactory tagFlyweightFactory;

    @Override
    @Transactional
    public TagComponent createTag(String name) {
//        if (tagRepository.existsByName(name)) {
//            throw TagException.fromMessage("Tag with name '" + name + "' already exists");
//        }
//        L3 flyweight edit
        String normalizedName = name.toLowerCase().trim();
        if (tagRepository.existsByName(normalizedName)) {
            throw TagException.fromMessage("Tag with name '" + name + "' already exists");
        }

        Tag tag = tagFlyweightFactory.getTag(normalizedName);

        return tagRepository.save(tag);
    }

    @Override
    @Transactional
    public TagGroup createTagGroup(String name, String description) {
        if (tagRepository.existsByName(name)) {
            throw TagException.fromMessage("Tag group with name '" + name + "' already exists");
        }

        TagGroup tagGroup = TagGroup.builder()
                .name(name)
                .description(description)
                .children(new ArrayList<>())
                .build();

        return (TagGroup) tagRepository.save(tagGroup);
    }

    @Override
    @Transactional
    public void addTagToGroup(Long tagId, Long groupId) {
        TagComponent tag = tagRepository.findById(tagId)
                .orElseThrow(() -> TagException.fromMessage("Tag not found with id: " + tagId));

        TagComponent group = tagRepository.findById(groupId)
                .orElseThrow(() -> TagException.fromMessage("Tag group not found with id: " + groupId));

        if (!group.isComposite()) {
            throw TagException.fromMessage("Target is not a tag group");
        }

        ((TagGroup) group).add(tag);
        tagRepository.save(group);
    }

    @Override
    @Transactional
    public void removeTagFromGroup(Long tagId, Long groupId) {
        TagComponent tag = tagRepository.findById(tagId)
                .orElseThrow(() -> TagException.fromMessage("Tag not found with id: " + tagId));

        TagComponent group = tagRepository.findById(groupId)
                .orElseThrow(() -> TagException.fromMessage("Tag group not found with id: " + groupId));

        if (!group.isComposite()) {
            throw TagException.fromMessage("Target is not a tag group");
        }

        ((TagGroup) group).remove(tag);
        tagRepository.save(group);
    }

    @Override
    @Transactional
    public void deleteTag(Long tagId) {
        TagComponent tag = tagRepository.findById(tagId)
                .orElseThrow(() -> TagException.fromMessage("Tag not found with id: " + tagId));

        if (!tag.isComposite()) {
            Tag leafTag = (Tag) tag;
            for (Post post : new HashSet<>(leafTag.getPosts())) {
                post.removeTag(leafTag);
                postRepository.save(post);
            }
        }

        // usage L3 flyweight
        tagFlyweightFactory.removeTag(tag.getName());

        tagRepository.delete(tag);
    }

    @Override
    public List<TagComponent> getAllTags() {
        return tagRepository.findAll();
    }

    // usage L3 flyweight
    @Override
    public Map<String, Tag> getAllTagsNames() {
        return tagFlyweightFactory.getAllTags();
    }

    @Override
    public List<TagComponent> searchTags(String query) {
        return tagRepository.findByNameContainingIgnoreCase(query);
    }

    @Override
    public TagComponent getTagById(Long tagId) {
        return tagRepository.findById(tagId)
                .orElseThrow(() -> TagException.fromMessage("Tag not found with id: " + tagId));
    }

    @Override
    public Set<Tag> getTagsForPost(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> TagException.fromMessage("Post not found with id: " + postId));
        return post.getTags();
    }

    @Override
    @Transactional
    public void addTagToPost(Long postId, Long tagId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> TagException.fromMessage("Post not found with id: " + postId));

        TagComponent tagComponent = tagRepository.findById(tagId)
                .orElseThrow(() -> TagException.fromMessage("Tag not found with id: " + tagId));

        if (tagComponent.isComposite()) {
            throw TagException.fromMessage("Cannot add a tag group directly to a post");
        }

        Tag tag = (Tag) tagComponent;
        post.addTag(tag);
        postRepository.save(post);
    }

    @Override
    @Transactional
    public void removeTagFromPost(Long postId, Long tagId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> TagException.fromMessage("Post not found with id: " + postId));

        TagComponent tagComponent = tagRepository.findById(tagId)
                .orElseThrow(() -> TagException.fromMessage("Tag not found with id: " + tagId));

        if (tagComponent.isComposite()) {
            throw TagException.fromMessage("Cannot remove a tag group from a post");
        }

        Tag tag = (Tag) tagComponent;
        post.removeTag(tag);
        postRepository.save(post);
    }

    @Override
    public List<Post> getPostsByTag(Long tagId) {
        TagComponent tagComponent = tagRepository.findById(tagId)
                .orElseThrow(() -> TagException.fromMessage("Tag not found with id: " + tagId));

        if (tagComponent.isComposite()) {
            Set<Post> posts = new HashSet<>();
            collectPostsFromTagGroup((TagGroup) tagComponent, posts);
            return new ArrayList<>(posts);
        } else {
            return new ArrayList<>(((Tag) tagComponent).getPosts());
        }
    }

    private void collectPostsFromTagGroup(TagGroup tagGroup, Set<Post> posts) {
        for (TagComponent child : tagGroup.getChildren()) {
            if (child.isComposite()) {
                collectPostsFromTagGroup((TagGroup) child, posts);
            } else {
                posts.addAll(((Tag) child).getPosts());
            }
        }
    }

    //    usage L3 flyweight
    @Override
    @Transactional
    public Set<Tag> getOrCreateTags(Set<String> tagNames) {
        return tagNames.stream()
                .map(name -> {
                    Tag tag = tagFlyweightFactory.getTag(name);

                    if (tag.getId() == null) {
                        return tagRepository.save(tag);
                    }
                    return tag;
                })
                .collect(Collectors.toSet());
    }

    @Override
    @Transactional
    public void initializeTagPool() {
        List<TagComponent> allTags = tagRepository.findAll();

        for (TagComponent component : allTags) {
            if (!component.isComposite()) {
                Tag tag = (Tag) component;
                tagFlyweightFactory.addTagToPool(tag);
            }
        }
    }

    @Override
    public int getTagPoolSize() {
        return tagFlyweightFactory.getPoolSize();
    }
}
