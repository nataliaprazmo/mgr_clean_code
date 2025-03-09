package tomasz.test.databases;

import java.sql.*;

public class LogsDatabaseConnection {
    private static LogsDatabaseConnection instance;
    private Connection connection;

    private final String URL = "jdbc:h2:file:./secondarydb;DB_CLOSE_DELAY=-1";
    private final String USERNAME = "sa"; // Default H2 username
    private final String PASSWORD = ""; // Default empty password

    private LogsDatabaseConnection() {
        try {
            // Load the H2 JDBC driver
            Class.forName("org.h2.Driver");

            this.connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);

            initializeDatabase();
        } catch (ClassNotFoundException | SQLException e) {
            throw new RuntimeException("Failed to initialize H2 database connection", e);
        }
    }

    public static synchronized LogsDatabaseConnection getInstance() {
        if (instance == null) {
            instance = new LogsDatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get H2 database connection", e);
        }
        return connection;
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to close H2 database connection", e);
        }
    }

    // Initialize database tables if needed
    private void initializeDatabase() {
        try {
            Statement stmt = connection.createStatement();

            // Example: Create your table if it doesn't exist
            String createTableSQL =
                    "CREATE TABLE IF NOT EXISTS your_table (" +
                            "id INT AUTO_INCREMENT PRIMARY KEY, " +
                            "field1 VARCHAR(255), " +
                            "field2 VARCHAR(255))";

            stmt.execute(createTableSQL);
            stmt.close();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize H2 database schema", e);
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