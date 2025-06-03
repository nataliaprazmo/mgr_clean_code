package tomasz.test.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import tomasz.test.loggers.LoggingSystem;
import tomasz.test.models.logEntry.LogEntry;
import tomasz.test.models.logEntry.LogEntryCollection;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

@RestController
public class LogsController {
    private final ObjectMapper objectMapper = new ObjectMapper();

    // t8 zasady2 - Kontroler zależy od abstrakcji, a nie od implementacji (DIP)
    // Zależność od abstrakcji, nie konkretnej implementacji
    private final LoggingSystem loggingSystem;

    @Autowired
    public LogsController(LoggingSystem loggingSystem) {
        this.loggingSystem = loggingSystem;
    }
    // end t8 zasady2

    // usage t8 zasady2 - Kontroler używa abstrakcji bez znajomości konkretnej
    // implementacji
    @GetMapping("/logs")
    public String getLogs() throws Exception {
        Set<LogEntry> logEntries = loggingSystem.getLogsAsSet();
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
    // end t8 zasady2
}