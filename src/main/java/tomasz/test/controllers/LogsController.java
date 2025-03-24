package tomasz.test.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import tomasz.test.loggers.DatabaseLogger;
import tomasz.test.models.logEntry.LogEntry;
import tomasz.test.models.logEntry.LogEntryCollection;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

@RestController
public class LogsController {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @GetMapping("/logs")
    public String getLogs() throws Exception {
        Set<LogEntry> logEntries = DatabaseLogger.getInstance().getLogsAsSet();
        // L4 iterator usage
        LogEntryCollection logCollection = new LogEntryCollection(logEntries);
        Iterator<LogEntry> iterator = logCollection.createIterator();

        List<LogEntry> result = new ArrayList<>();
        while (iterator.hasNext()) {
            result.add(iterator.next());
        }

        return objectMapper.writerWithDefaultPrettyPrinter()
                .writeValueAsString(result);
    }
}