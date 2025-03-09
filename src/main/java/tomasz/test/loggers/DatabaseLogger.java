package tomasz.test.loggers;

import tomasz.test.databases.LogsDatabaseConnection;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;

//start L1 Singleton
public class DatabaseLogger {
    private static volatile DatabaseLogger instance;
    private final LogsDatabaseConnection dbConnection;

    public enum LogLevel {
        INFO, WARNING, ERROR, DEBUG
    }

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

    public String getRecentLogs(int limit) {
        StringBuilder result = new StringBuilder();
        try {
            String sql = "SELECT * FROM logs ORDER BY timestamp DESC LIMIT ?";
            var resultSet = dbConnection.executeQuery(sql, limit);

            while (resultSet.next()) {
                String timestamp = resultSet.getTimestamp("timestamp").toString();
                String eventType = resultSet.getString("event_type");
                String logMessage = resultSet.getString("message");

                result.append(timestamp)
                        .append(" [").append(eventType).append("] ")
                        .append(logMessage)
                        .append("\n");
            }

            resultSet.getStatement().close();
            resultSet.close();
        } catch (SQLException e) {
            return "Error retrieving logs: " + e.getMessage();
        }

        return result.toString();
    }

    private void addLog(java.sql.Date createdAt, String eventType, String message) throws SQLException {
        String sql = "INSERT INTO logs (created_at, event_type, message) VALUES (?, ?, ?)";
        dbConnection.executeUpdate(sql, createdAt, eventType, message);
    }

    private ResultSet getLogs() throws SQLException {
        return dbConnection.executeQuery("SELECT * FROM logs ORDER BY timestamp DESC");
    }

    public void close() {
        dbConnection.closeConnection();
    }
}