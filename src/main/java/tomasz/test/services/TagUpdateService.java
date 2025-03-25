package tomasz.test.services;

import tomasz.test.exceptions.CustomException;

import java.util.Set;

// extracted for L4 command
public interface TagUpdateService {
    void handleTagsUpdate(Long postId, Set<String> tagNames) throws CustomException;
}
