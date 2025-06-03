package tomasz.test.loggers;

import org.springframework.stereotype.Component;
import tomasz.test.databases.LogsDatabaseConnection;
import tomasz.test.models.logEntry.LogEntry;
import tomasz.test.observers.LogObserver;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * Implementacja systemu logowania opartego na bazie danych
 * Implementacja zasady odwracania zależności (DIP)
 */
@Component
public class DatabaseLoggerSystem extends AbstractLoggingSystem implements LogObserver {
    private static volatile DatabaseLoggerSystem instance;
    private final LogsDatabaseConnection dbConnection;

    private DatabaseLoggerSystem() {
        this.dbConnection = LogsDatabaseConnection.getInstance();
    }

    public static DatabaseLoggerSystem getInstance() {
        if (instance == null) {
            createInstanceIfNeeded();
        }
        return instance;
    }

    private static synchronized void createInstanceIfNeeded() {
        if (instance == null) {
            instance = new DatabaseLoggerSystem();
        }
    }

    @Override
    public void log(LogLevel level, String message) {
        try {
            java.sql.Date sqlDate = new java.sql.Date(getCurrentDate().getTime());
            addLog(sqlDate, level.toString(), message);
        } catch (SQLException e) {
            System.err.println("Failed to write log to database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void addLog(java.sql.Date createdAt, String eventType, String message) throws SQLException {
        String sql = "INSERT INTO logs (created_at, event_type, message) VALUES (?, ?, ?)";
        dbConnection.executeUpdate(sql, createdAt, eventType, message);
    }

    private ResultSet getLogs() throws SQLException {
        return dbConnection.executeQuery("SELECT * FROM logs ORDER BY timestamp DESC");
    }

    @Override
    protected void populateLogSet(Set<LogEntry> logSet) throws SQLException {
        try (ResultSet rs = getLogs()) {
            while (rs.next()) {
                LogEntry entry = createLogEntryFromResultSet(rs);
                logSet.add(entry);
            }
        }
    }

    private LogEntry createLogEntryFromResultSet(ResultSet rs) throws SQLException {
        return new LogEntry(
                rs.getTimestamp("created_at"),
                rs.getString("event_type"),
                rs.getString("message"));
    }

    @Override
    public void initialize() {

    }

    @Override
    public void close() {
        dbConnection.closeConnection();
    }

    @Override
    public void clearLogs() {

    }

    @Override
    public void update(String message) {
        log(LogLevel.INFO, message);
    }

    @Override
    public List<LogEntry> getLogsByLevel(LogLevel level) throws SQLException {
        List<LogEntry> logs = new ArrayList<>();
        String sql = "SELECT * FROM logs WHERE event_type = ? ORDER BY created_at DESC";
        try (ResultSet rs = dbConnection.executeQuery(sql, level.toString())) {
            while (rs.next()) {
                LogEntry entry = createLogEntryFromResultSet(rs);
                logs.add(entry);
            }
        }
        return logs;
    }

    @Override
    public List<LogEntry> getLogsByTimeRange(Date from, Date to) throws SQLException {
        List<LogEntry> logs = new ArrayList<>();
        String sql = "SELECT * FROM logs WHERE created_at BETWEEN ? AND ? ORDER BY created_at DESC";
        try (ResultSet rs = dbConnection.executeQuery(sql,
                new Timestamp(from.getTime()),
                new Timestamp(to.getTime()))) {
            while (rs.next()) {
                logs.add(createLogEntryFromResultSet(rs));
            }
        }
        return logs;
    }
}
