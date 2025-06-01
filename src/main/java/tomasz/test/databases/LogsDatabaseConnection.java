package tomasz.test.databases;

import tomasz.test.exceptions.DatabaseException;

import java.sql.*;

//start L1 Singleton
public class LogsDatabaseConnection {
    private static volatile LogsDatabaseConnection instance;
    private Connection connection;
    // T9 jeden poziom abstrakcji top to bottom
    // Poziom L1 - deklaracje stałych i pól (najwyższy poziom abstrakcji)
    // Eliminacja magicznych wartości - zamiana na stałe z bardziej znaczącymi nazwami
//    private static final String URL = "jdbc:h2:file:./logsDatabase;DB_CLOSE_DELAY=-1";
//    private static final String USERNAME = "sa";
//    private static final String PASSWORD = "";
    private static final String DATABASE_URL = "jdbc:h2:file:./logsDatabase;DB_CLOSE_DELAY=-1";
    private static final String DATABASE_USERNAME = "sa";
    private static final String DATABASE_PASSWORD = "";
    private static final String DRIVER_CLASS_NAME = "org.h2.Driver";

    // wydzielenie różnych funkcjonalności do funkcji
    private LogsDatabaseConnection() {
        try {
            initializeDriver();
            establishConnection();
            createLogTableSchema();
        } catch (ClassNotFoundException | SQLException e) {
//            throw new RuntimeException("Failed to initialize H2 database connection", e);
            // Rzucanie wyjątku specyficznego dla problemu zamiast ogólnego RuntimeException
            throw DatabaseException.driverNotFound(e);
        }
    }

    // Poziom L2 - metody publiczne (interfejs klasy)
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
            if (isConnectionClosed()) {
//                synchronized (this) {
//                    if (connection == null || connection.isClosed()) {
//                        connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
//                    }
//                }
                reestablishConnection();
            }
        } catch (SQLException e) {
//            throw new RuntimeException("Failed to get H2 database connection", e);
            throw DatabaseException.connectionFailed(e);
        }
        return connection;
    }

    // Poziom L3 - metody pomocnicze średniego poziomu
    // T9 jedna rola funkcji
    private boolean isConnectionClosed() throws SQLException {
        return connection == null || connection.isClosed();
    }

    // T9 jedna rola funkcji
    private synchronized void reestablishConnection() throws SQLException {
        if (isConnectionClosed()) {
            connection = DriverManager.getConnection(DATABASE_URL, DATABASE_USERNAME, DATABASE_PASSWORD);
        }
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

    // T9 jedna rola funkcji
    private synchronized void closeConnectionIfOpen() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    // T9 znacząca nazwa
    // private void initializeDatabase()
    private void createLogTableSchema() {
        try {
            executeDDLStatement(createLogTableSQL());
        } catch (SQLException e) {
            throw DatabaseException.databaseSchemaInitializationFailed(e);
        }
    }

    // Poziom L4 - metody szczegółowe
    // T9 jedna rola funkcji
    private void initializeDriver() throws ClassNotFoundException {
        Class.forName(DRIVER_CLASS_NAME);
    }

    // T9 jedna rola funkcji
    private void establishConnection() throws SQLException {
        this.connection = DriverManager.getConnection(DATABASE_URL, DATABASE_USERNAME, DATABASE_PASSWORD);
    }

    // T9 jedna rola funkcji
    private void executeDDLStatement(String sql) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    // T9 jedna rola funkcji
    private String createLogTableSQL() {
        return "CREATE TABLE IF NOT EXISTS logs (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "created_at DATE, " +
                "event_type VARCHAR(100), " +
                "message TEXT)";
    }

    public ResultSet executeQuery(String sql) throws SQLException {
        PreparedStatement statement = getConnection().prepareStatement(sql);
        return statement.executeQuery();
    }

    public ResultSet executeQuery(String sql, Object... params) throws SQLException {
        PreparedStatement statement = prepareStatement(sql, params);
        return statement.executeQuery();
    }

    public void executeUpdate(String sql, Object... params) throws SQLException {
        PreparedStatement statement = prepareStatement(sql, params);
        statement.executeUpdate();
    }

    // T9 nie powtarzanie kodu
    // eliminacja powtarzającego się kodu - przygotowanie PreparedStatement
    private PreparedStatement prepareStatement(String sql, Object... params) throws SQLException {
        PreparedStatement statement = getConnection().prepareStatement(sql);
        setStatementParameters(statement, params);
        return statement;
    }

    // T9 jedna rola funkcji
    private void setStatementParameters(PreparedStatement statement, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            statement.setObject(i + 1, params[i]);
        }
    }
}