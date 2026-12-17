package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseAccess implements AutoCloseable {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/store";

    private final String url;
    private final String username;
    private final String password;
    private Connection connection;

    public DatabaseAccess() {
        this(
                setting("onlinestore.db.url", "ONLINESTORE_DB_URL", DEFAULT_URL),
                setting("onlinestore.db.username", "ONLINESTORE_DB_USERNAME", null),
                setting("onlinestore.db.password", "ONLINESTORE_DB_PASSWORD", null)
        );
    }

    public DatabaseAccess(String url, String username, String password) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("URL del database obbligatorio");
        }
        this.url = url;
        this.username = username;
        this.password = password;
    }

    public Connection getConnection() throws SQLException {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new SQLException(
                    "Configurare ONLINESTORE_DB_USERNAME e ONLINESTORE_DB_PASSWORD");
        }
        if (connection == null || connection.isClosed() || !connection.isValid(2)) {
            connection = DriverManager.getConnection(url, username, password);
        }
        return connection;
    }

    @Override
    public void close() throws SQLException {
        if (connection != null && !connection.isClosed()) connection.close();
    }

    private static String setting(String property, String environment, String fallback) {
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) value = System.getenv(environment);
        return value == null || value.isBlank() ? fallback : value;
    }
}
