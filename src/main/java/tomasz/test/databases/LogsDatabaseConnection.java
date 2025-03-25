package tomasz.test.databases;

import java.sql.*;

//start L1 Singleton
public class LogsDatabaseConnection {
    private static volatile LogsDatabaseConnection instance;
    private Connection connection;
    private final String URL = "jdbc:h2:file:./logsDatabase;DB_CLOSE_DELAY=-1";
    private final String USERNAME = "sa";
    private final String PASSWORD = "";

    private LogsDatabaseConnection() {
        try {
            Class.forName("org.h2.Driver");
            this.connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            initializeDatabase();
        } catch (ClassNotFoundException | SQLException e) {
            throw new RuntimeException("Failed to initialize H2 database connection", e);
        }
    }

    public static LogsDatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (LogsDatabaseConnection.class) {
                if (instance == null) {
                    instance = new LogsDatabaseConnection();
                }
            }
        }
        return instance;
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                synchronized (this) {
                    if (connection == null || connection.isClosed()) {
                        connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get H2 database connection", e);
        }
        return connection;
    }

    public void closeConnection() {
        try {
            synchronized (this) {
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to close H2 database connection", e);
        }
    }

    private void initializeDatabase() {
        try {
            Statement stmt = connection.createStatement();
            String createTableSQL =
                    "CREATE TABLE IF NOT EXISTS logs (" +
                            "id INT AUTO_INCREMENT PRIMARY KEY, " +
                            "timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                            "created_at DATE, " +
                            "event_type VARCHAR(100), " +
                            "message TEXT)";
            stmt.execute(createTableSQL);
            stmt.close();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize logs table schema", e);
        }
    }

    public ResultSet executeQuery(String sql) throws SQLException {
        PreparedStatement statement = getConnection().prepareStatement(sql);
        return statement.executeQuery();
    }

    public ResultSet executeQuery(String sql, Object... params) throws SQLException {
        PreparedStatement statement = getConnection().prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            statement.setObject(i + 1, params[i]);
        }
        return statement.executeQuery();
    }

    public int executeUpdate(String sql, Object... params) throws SQLException {
        PreparedStatement statement = getConnection().prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            statement.setObject(i + 1, params[i]);
        }
        return statement.executeUpdate();
    }
}