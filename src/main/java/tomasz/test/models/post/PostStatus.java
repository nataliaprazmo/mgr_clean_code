package tomasz.test.models.post;

import java.util.Arrays;

public enum PostStatus {
    DRAFT,
    PUBLISHED,
    ARCHIVED;

    public static String[] getStatuses() {
        return Arrays.stream(PostStatus.values())
                .map(Enum::name)
                .toArray(String[]::new);
    }
}


