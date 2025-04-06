package tomasz.test.loggers;

import org.springframework.stereotype.Component;
import tomasz.test.databases.LogsDatabaseConnection;
import tomasz.test.models.logEntry.LogEntry;
import tomasz.test.observers.LogObserver;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.Set;

//start L1 Singleton
@Component
public class DatabaseLogger implements LogObserver{
    private static volatile DatabaseLogger instance;
    private final LogsDatabaseConnection dbConnection;

    private DatabaseLogger() {
        this.dbConnection = LogsDatabaseConnection.getInstance();
    }

    public static DatabaseLogger getInstance() {
        if (instance == null) {
            synchronized (DatabaseLogger.class) {
                if (instance == null) {
                    instance = new DatabaseLogger();
                }
            }
        }
        return instance;
    }

    public void log(LogLevel level, String message) {
        try {
            Date now = new Date();
            java.sql.Date sqlDate = new java.sql.Date(now.getTime());
            addLog(sqlDate, level.toString(), message);
        } catch (SQLException e) {
            System.err.println("Failed to write log to database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void info(String message) {
        log(LogLevel.INFO, message);
    }

    public void warning(String message) {
        log(LogLevel.WARNING, message);
    }

    public void error(String message) {
        log(LogLevel.ERROR, message);
    }

    public void debug(String message) {
        log(LogLevel.DEBUG, message);
    }

    public void exception(String message, Exception exception) {
        StringBuilder sb = new StringBuilder();
        sb.append(message).append(": ").append(exception.getMessage());

        StackTraceElement[] stackTrace = exception.getStackTrace();
        if (stackTrace.length > 0) {
            sb.append(" | Stack: ");
            for (int i = 0; i < Math.min(3, stackTrace.length); i++) {
                sb.append(stackTrace[i].toString());
                if (i < Math.min(3, stackTrace.length) - 1) {
                    sb.append(" <- ");
                }
            }
        }

        log(LogLevel.ERROR, sb.toString());
    }

    private void addLog(java.sql.Date createdAt, String eventType, String message) throws SQLException {
        String sql = "INSERT INTO logs (created_at, event_type, message) VALUES (?, ?, ?)";
        dbConnection.executeUpdate(sql, createdAt, eventType, message);
    }

    private ResultSet getLogs() throws SQLException {
        return dbConnection.executeQuery("SELECT * FROM logs ORDER BY timestamp DESC");
    }

    public Set<LogEntry> getLogsAsSet() throws SQLException {
        Set<LogEntry> logSet = new java.util.HashSet<>(Set.of()); // Preserves insertion order
        try (ResultSet rs = getLogs()) { // Automatically closes the ResultSet
            while (rs.next()) {
                LogEntry entry = new LogEntry(
                        rs.getTimestamp("created_at"),
                        rs.getString("event_type"),
                        rs.getString("message")
                );
                logSet.add(entry);
            }
        }
        return logSet;
    }

    public void close() {
        dbConnection.closeConnection();
    }

    @Override
    public void update(String message) {
        log(LogLevel.INFO, message);
    }
}