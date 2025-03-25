package tomasz.test.models.logEntry;

import tomasz.test.utils.IterableCollection;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

// L4 iterator start
public class LogEntryCollection implements IterableCollection<LogEntry> {
    private final Set<LogEntry> logs;

    public LogEntryCollection(Set<LogEntry> logs) {
        this.logs = logs;
    }

    @Override
    public Iterator<LogEntry> createIterator() {
        return new LogEntryIterator(logs);
    }
}