package tomasz.test.services.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tomasz.test.exceptions.TagException;
import tomasz.test.models.Post;
import tomasz.test.models.tags.Tag;
import tomasz.test.models.tags.TagComponent;
import tomasz.test.models.tags.TagGroup;
import tomasz.test.repositories.PostRepository;
import tomasz.test.repositories.TagRepository;
import tomasz.test.services.TagService;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TagServiceImpl implements TagService {

    private final TagRepository tagRepository;
    private final PostRepository postRepository;

    @Override
    @Transactional
    public TagComponent createTag(String name) {
        if (tagRepository.existsByName(name)) {
            throw TagException.fromMessage("Tag with name '" + name + "' already exists");
        }

        Tag tag = Tag.builder()
                .name(name)
                .posts(new HashSet<>())
                .build();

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

        tagRepository.delete(tag);
    }

    @Override
    public List<TagComponent> getAllTags() {
        return tagRepository.findAll();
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
}
