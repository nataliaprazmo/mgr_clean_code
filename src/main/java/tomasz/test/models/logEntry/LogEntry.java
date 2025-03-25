package tomasz.test.models.logEntry;

import java.sql.Timestamp;

public class LogEntry {
    private final Timestamp timestamp;
    private final String eventType;
    private final String message;

    public LogEntry(Timestamp timestamp, String eventType, String message) {
        this.timestamp = timestamp;
        this.eventType = eventType;
        this.message = message;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public String getEventType() {
        return eventType;
    }

    public String getMessage() {
        return message;
    }
}