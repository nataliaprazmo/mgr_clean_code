package tomasz.test.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tomasz.test.exceptions.CustomException;
import tomasz.test.models.tags.Tag;
import tomasz.test.services.PostService;
import tomasz.test.services.TagService;
import tomasz.test.services.TagUpdateService;

import java.util.Set;
import java.util.stream.Collectors;

// extracted for L4 command
@Service
@RequiredArgsConstructor
public class TagUpdateServiceImpl implements TagUpdateService {
    private final TagService tagService;
    private final PostService postService;

    @Override
    public void handleTagsUpdate(Long postId, Set<String> tagNames) throws CustomException {
        if (tagNames != null && !tagNames.isEmpty()) {
            Set<Tag> existingTags = tagService.getTagsForPost(postId);

            Set<String> existingTagNames = existingTags.stream()
                    .map(Tag::getName)
                    .collect(Collectors.toSet());

            Set<Long> tagsToRemove = existingTags.stream()
                    .filter(tag -> !tagNames.contains(tag.getName()))
                    .map(Tag::getId)
                    .collect(Collectors.toSet());

            for (Long tagId : tagsToRemove) {
                tagService.removeTagFromPost(postId, tagId);
            }

            Set<String> tagsToAdd = tagNames.stream()
                    .filter(tag -> !existingTagNames.contains(tag))
                    .collect(Collectors.toSet());

            if (!tagsToAdd.isEmpty()) {
                postService.addTagsToPost(postId, tagsToAdd);
            }
        }
    }
}
