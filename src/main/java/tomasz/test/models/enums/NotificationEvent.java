package tomasz.test.models.enums;

public enum NotificationEvent {
    COMMENT_ADDED,
    POST_LIKED,
    COMMENT_REPLIED;

    public String getDisplayName() {
        return this.name().toLowerCase().replace("_", " ");
    }
}
