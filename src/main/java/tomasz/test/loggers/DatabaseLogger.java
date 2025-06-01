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
public class DatabaseLogger implements LogObserver {
    private static volatile DatabaseLogger instance;
    private final LogsDatabaseConnection dbConnection;
    // T9 wyeliminowanie magicznej liczby
    private static final int MAX_STACK_TRACE_DEPTH = 3;
    private static final String STACK_TRACE_SEPARATOR = " <- ";

    private DatabaseLogger() {
        this.dbConnection = LogsDatabaseConnection.getInstance();
    }

    public static DatabaseLogger getInstance() {
        if (instance == null) {
//            synchronized (DatabaseLogger.class) {
//                if (instance == null) {
//                    instance = new DatabaseLogger();
//                }
//            }
            createInstanceIfNeeded();
        }
        return instance;
    }

    private static synchronized void createInstanceIfNeeded() {
        if (instance == null) {
            instance = new DatabaseLogger();
        }
    }

    public void log(LogLevel level, String message) {
        try {
            java.sql.Date sqlDate = getCurrentSqlDate();
            addLog(sqlDate, level.toString(), message);
        } catch (SQLException e) {
            handleLoggingError(e);
        }
    }

    private java.sql.Date getCurrentSqlDate() {
        Date now = new Date();
        return new java.sql.Date(now.getTime());
    }

    private void handleLoggingError(SQLException e) {
        System.err.println("Failed to write log to database: " + e.getMessage());
        e.printStackTrace();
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

    // wydzielenie różnych funkcjonalności do funkcji
//    public void exception(String message, Exception exception) {
//        StringBuilder sb = new StringBuilder();
//        sb.append(message).append(": ").append(exception.getMessage());
//
//        StackTraceElement[] stackTrace = exception.getStackTrace();
//        if (stackTrace.length > 0) {
//            sb.append(" | Stack: ");
//            for (int i = 0; i < Math.min(3, stackTrace.length); i++) {
//                sb.append(stackTrace[i].toString());
//                if (i < Math.min(3, stackTrace.length) - 1) {
//                    sb.append(" <- ");
//                }
//            }
//        }
//
//        log(LogLevel.ERROR, sb.toString());
//    }
    public void exception(String message, Exception exception) {
        String formattedMessage = formatExceptionMessage(message, exception);
        log(LogLevel.ERROR, formattedMessage);
    }

    // T9 jedna rola funkcji
    private String formatExceptionMessage(String message, Exception exception) {
        StringBuilder sb = new StringBuilder();
        sb.append(message).append(": ").append(exception.getMessage());

        appendStackTraceInfo(sb, exception);

        return sb.toString();
    }

    // T9 jedna rola funkcji
    private void appendStackTraceInfo(StringBuilder sb, Exception exception) {
        StackTraceElement[] stackTrace = exception.getStackTrace();
        if (stackTrace.length > 0) {
            sb.append(" | Stack: ");
            appendLimitedStackTrace(sb, stackTrace);
        }
    }

    // T9 jedna rola funkcji
    private void appendLimitedStackTrace(StringBuilder sb, StackTraceElement[] stackTrace) {
        int traceDepth = Math.min(MAX_STACK_TRACE_DEPTH, stackTrace.length);

        for (int i = 0; i < traceDepth; i++) {
            sb.append(stackTrace[i].toString());
            if (i < traceDepth - 1) {
                sb.append(STACK_TRACE_SEPARATOR);
            }
        }
    }

    private void addLog(java.sql.Date createdAt, String eventType, String message) throws SQLException {
        String sql = "INSERT INTO logs (created_at, event_type, message) VALUES (?, ?, ?)";
        dbConnection.executeUpdate(sql, createdAt, eventType, message);
    }

    private ResultSet getLogs() throws SQLException {
        return dbConnection.executeQuery("SELECT * FROM logs ORDER BY timestamp DESC");
    }

//    public Set<LogEntry> getLogsAsSet() throws SQLException {
//        Set<LogEntry> logSet = new java.util.HashSet<>(Set.of()); // Preserves insertion order
//        try (ResultSet rs = getLogs()) { // Automatically closes the ResultSet
//            while (rs.next()) {
//                LogEntry entry = new LogEntry(
//                        rs.getTimestamp("created_at"),
//                        rs.getString("event_type"),
//                        rs.getString("message")
//                );
//                logSet.add(entry);
//            }
//        }
//        return logSet;
//    }

    // wydzielenie różnych funkcjonalności do funkcji
    public Set<LogEntry> getLogsAsSet() throws SQLException {
        Set<LogEntry> logSet = createEmptyLogSet();
        populateLogSet(logSet);
        return logSet;
    }

    // T9 jedna rola funkcji
    private Set<LogEntry> createEmptyLogSet() {
        return new java.util.HashSet<>();
    }

    // T9 jedna rola funkcji
    private void populateLogSet(Set<LogEntry> logSet) throws SQLException {
        try (ResultSet rs = getLogs()) { // Automatycznie zamyka ResultSet
            addLogsFromResultSet(logSet, rs);
        }
    }

    // T9 jedna rola funkcji
    private void addLogsFromResultSet(Set<LogEntry> logSet, ResultSet rs) throws SQLException {
        while (rs.next()) {
            LogEntry entry = createLogEntryFromResultSet(rs);
            logSet.add(entry);
        }
    }

    // T9 jedna rola funkcji
    private LogEntry createLogEntryFromResultSet(ResultSet rs) throws SQLException {
        return new LogEntry(
                rs.getTimestamp("created_at"),
                rs.getString("event_type"),
                rs.getString("message")
        );
    }

    public void close() {
        dbConnection.closeConnection();
    }

    @Override
    public void update(String message) {
        log(LogLevel.INFO, message);
    }
}