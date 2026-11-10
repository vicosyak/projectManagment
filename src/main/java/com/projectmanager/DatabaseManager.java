package com.projectmanager;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseManager {

    private static final String CONFIG_FILE = "db.properties";

    private final String url;
    private final String user;
    private final String password;
    private Connection connection;

    private DatabaseManager() {
        Properties props = new Properties();
        try (InputStream in = DatabaseManager.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (in != null) {
                load(props, in);
            }
        } catch (IOException ignored) {
        }
        Path external = Path.of(CONFIG_FILE);
        if (Files.isRegularFile(external)) {
            try (InputStream in = Files.newInputStream(external)) {
                load(props, in);
            } catch (IOException ignored) {
            }
        }
        this.url = props.getProperty("db.url", "jdbc:mysql://localhost:3306/projects_db?serverTimezone=UTC");
        this.user = props.getProperty("db.user", "pm_user");
        this.password = props.getProperty("db.password", "");
    }

    private static void load(Properties props, InputStream in) throws IOException {
        try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            props.load(reader);
        }
    }

    private static final class Holder {
        private static final DatabaseManager INSTANCE = new DatabaseManager();
    }

    public static DatabaseManager getInstance() {
        return Holder.INSTANCE;
    }

    public synchronized void connect() throws SQLException {
        close();
        connection = DriverManager.getConnection(url, user, password);
    }

    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed() || !connection.isValid(2)) {
            connect();
        }
        return connection;
    }

    public synchronized void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
            }
            connection = null;
        }
    }
}
