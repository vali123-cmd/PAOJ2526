package ro.banking.db;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

public class DatabaseConnection {
    private static final String URL = "jdbc:sqlite:banking.db";
    private static DatabaseConnection instance;
    private final Connection connection;

    private DatabaseConnection() {
        try {
            Class.forName("org.sqlite.JDBC");
            this.connection = DriverManager.getConnection(URL);
            this.connection.createStatement().execute("PRAGMA foreign_keys = ON;");
            initSchema();
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Nu se poate conecta la baza de date: " + e.getMessage(), e);
        }
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) instance = new DatabaseConnection();
        return instance;
    }

    public Connection getConnection() { return connection; }

    private void initSchema() {
        try (InputStream in = getClass().getResourceAsStream("/schema.sql")) {
            String sql;
            if (in != null) {
                sql = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))
                        .lines().collect(Collectors.joining("\n"));
            } else {
                throw new RuntimeException("Schema SQL nu a fost gasita in resurse.");
            }
            try (Statement st = connection.createStatement()) {
                for (String stmt : sql.split(";")) {
                    String s = stmt.trim();
                    if (!s.isEmpty()) st.execute(s);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Eroare initializare schema: " + e.getMessage(), e);
        }
    }
}
