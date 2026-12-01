package com.projectmanager;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Singleton (Initialization-on-demand Holder): єдина точка підключення до MySQL через JDBC.
 * Автоматично ініціалізує базу даних і таблиці при першому підключенні, якщо вони ще відсутні.
 */
public final class DatabaseManager {

    private static final String CONFIG_FILE = "db.properties";

    private final String url;
    private final String user;
    private final String password;
    private Connection connection;
    private boolean schemaInitialized;

    private DatabaseManager() {
        Properties props = new Properties();
        try (InputStream in = DatabaseManager.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (in != null) {
                load(props, in);
            }
        } catch (IOException ignored) {
            // використовуємо значення за замовчуванням
        }

        // 1. Перевіряємо db.properties поруч із JAR / EXE
        Path appDirConfig = resolveAppDir().resolve(CONFIG_FILE);
        loadExternalIfExists(props, appDirConfig);

        // 2. Перевіряємо db.properties у поточній робочій директорії (має найвищий пріоритет)
        Path workingDirConfig = Path.of(CONFIG_FILE);
        loadExternalIfExists(props, workingDirConfig);

        this.url = props.getProperty("db.url",
                "jdbc:mysql://localhost:3306/projects_db?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true");
        this.user = props.getProperty("db.user", "pm_user");
        this.password = props.getProperty("db.password", "pm_password");
    }

    private static Path resolveAppDir() {
        try {
            Path location = Path.of(DatabaseManager.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            return Files.isDirectory(location) ? location : location.getParent();
        } catch (URISyntaxException | SecurityException e) {
            return Path.of(".");
        }
    }

    private static void loadExternalIfExists(Properties props, Path path) {
        if (path != null && Files.isRegularFile(path)) {
            try (InputStream in = Files.newInputStream(path)) {
                load(props, in);
            } catch (IOException ignored) {
                // зовнішній файл недоступний
            }
        }
    }

    private static void load(Properties props, InputStream in) throws IOException {
        try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            props.load(reader);
        }
    }

    /** Ледача потокобезпечна ініціалізація (initialization-on-demand holder). */
    private static final class Holder {
        private static final DatabaseManager INSTANCE = new DatabaseManager();
    }

    public static DatabaseManager getInstance() {
        return Holder.INSTANCE;
    }

    public synchronized void connect() throws SQLException {
        close();
        ensureDatabaseExists();
        connection = DriverManager.getConnection(url, user, password);
        if (!schemaInitialized) {
            initializeTables(connection);
            schemaInitialized = true;
        }
    }

    /** Повертає активне з'єднання; за потреби підключається заново. */
    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed() || !connection.isValid(2)) {
            connect();
        }
        return connection;
    }

    /**
     * Якщо база даних із db.url ще не створена, намагається створити її через підключення до сервера без імені БД.
     * Якщо прав на CREATE DATABASE немає (наприклад, обмежений користувач), ігнорує і підключається напряму.
     */
    private void ensureDatabaseExists() {
        int queryIdx = url.indexOf('?');
        String basePart = queryIdx >= 0 ? url.substring(0, queryIdx) : url;
        String paramsPart = queryIdx >= 0 ? url.substring(queryIdx) : "";

        int slashIdx = basePart.lastIndexOf('/');
        if (slashIdx <= "jdbc:mysql://".length()) {
            return;
        }
        String serverUrl = basePart.substring(0, slashIdx) + "/" + paramsPart;
        String dbName = basePart.substring(slashIdx + 1).trim();
        if (dbName.isEmpty() || !dbName.matches("[a-zA-Z0-9_]+")) {
            return;
        }

        try (Connection serverConn = DriverManager.getConnection(serverUrl, user, password);
             Statement st = serverConn.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + dbName
                    + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        } catch (SQLException ignored) {
            // База може вже існувати або користувач має права лише на конкретну схему
        }
    }

    /** Автоматично створює всі таблиці застосунку, якщо вони ще не існують. */
    private static void initializeTables(Connection conn) throws SQLException {
        String[] ddlStatements = {
                """
                CREATE TABLE IF NOT EXISTS users (
                    id            INT AUTO_INCREMENT PRIMARY KEY,
                    email         VARCHAR(255) NOT NULL UNIQUE,
                    password_hash VARCHAR(255) NOT NULL,
                    full_name     VARCHAR(150) NOT NULL,
                    role          ENUM('MANAGER','MEMBER') NOT NULL DEFAULT 'MEMBER',
                    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                ) ENGINE=InnoDB
                """,
                """
                CREATE TABLE IF NOT EXISTS projects (
                    id          INT AUTO_INCREMENT PRIMARY KEY,
                    name        VARCHAR(200) NOT NULL,
                    description TEXT,
                    methodology ENUM('AGILE','KANBAN','RUP') NOT NULL DEFAULT 'KANBAN',
                    manager_id  INT NOT NULL,
                    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT fk_projects_manager FOREIGN KEY (manager_id)
                        REFERENCES users(id) ON DELETE RESTRICT
                ) ENGINE=InnoDB
                """,
                """
                CREATE TABLE IF NOT EXISTS project_members (
                    project_id INT NOT NULL,
                    user_id    INT NOT NULL,
                    role       ENUM('MANAGER','MEMBER') NOT NULL DEFAULT 'MEMBER',
                    added_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    PRIMARY KEY (project_id, user_id),
                    CONSTRAINT fk_pm_project FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
                    CONSTRAINT fk_pm_user    FOREIGN KEY (user_id)    REFERENCES users(id)    ON DELETE CASCADE
                ) ENGINE=InnoDB
                """,
                """
                CREATE TABLE IF NOT EXISTS iterations (
                    id         INT AUTO_INCREMENT PRIMARY KEY,
                    project_id INT NOT NULL,
                    name       VARCHAR(150) NOT NULL,
                    phase      ENUM('INCEPTION','ELABORATION','CONSTRUCTION','TRANSITION') NULL,
                    start_date DATE NOT NULL,
                    end_date   DATE NOT NULL,
                    CONSTRAINT chk_iter_dates CHECK (end_date >= start_date),
                    CONSTRAINT fk_iter_project FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
                ) ENGINE=InnoDB
                """,
                """
                CREATE TABLE IF NOT EXISTS versions (
                    id            INT AUTO_INCREMENT PRIMARY KEY,
                    project_id    INT NOT NULL,
                    version_name  VARCHAR(50) NOT NULL,
                    released_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    UNIQUE KEY uq_version (project_id, version_name),
                    CONSTRAINT fk_versions_project FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
                ) ENGINE=InnoDB
                """,
                """
                CREATE TABLE IF NOT EXISTS tasks (
                    id           INT AUTO_INCREMENT PRIMARY KEY,
                    project_id   INT NOT NULL,
                    iteration_id INT NULL,
                    version_id   INT NULL,
                    assignee_id  INT NULL,
                    title        VARCHAR(255) NOT NULL,
                    description  TEXT,
                    status       ENUM('TODO','IN_PROGRESS','DONE') NOT NULL DEFAULT 'TODO',
                    priority     ENUM('LOW','MEDIUM','HIGH') NOT NULL DEFAULT 'MEDIUM',
                    created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    INDEX idx_tasks_project_status (project_id, status),
                    CONSTRAINT fk_tasks_project   FOREIGN KEY (project_id)   REFERENCES projects(id)   ON DELETE CASCADE,
                    CONSTRAINT fk_tasks_iteration FOREIGN KEY (iteration_id) REFERENCES iterations(id) ON DELETE SET NULL,
                    CONSTRAINT fk_tasks_version   FOREIGN KEY (version_id)   REFERENCES versions(id)   ON DELETE SET NULL,
                    CONSTRAINT fk_tasks_assignee  FOREIGN KEY (assignee_id)  REFERENCES users(id)      ON DELETE SET NULL
                ) ENGINE=InnoDB
                """,
                """
                CREATE TABLE IF NOT EXISTS version_artifacts (
                    id          INT AUTO_INCREMENT PRIMARY KEY,
                    version_id  INT NOT NULL,
                    file_name   VARCHAR(255) NOT NULL,
                    file_size   BIGINT NOT NULL,
                    content     LONGBLOB NOT NULL,
                    uploaded_by INT NULL,
                    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT fk_artifacts_version FOREIGN KEY (version_id)  REFERENCES versions(id) ON DELETE CASCADE,
                    CONSTRAINT fk_artifacts_user    FOREIGN KEY (uploaded_by) REFERENCES users(id)    ON DELETE SET NULL
                ) ENGINE=InnoDB
                """,
                """
                CREATE TABLE IF NOT EXISTS attachments (
                    id          INT AUTO_INCREMENT PRIMARY KEY,
                    task_id     INT NOT NULL,
                    file_name   VARCHAR(255) NOT NULL,
                    file_size   BIGINT NOT NULL,
                    content     LONGBLOB NOT NULL,
                    uploaded_by INT NULL,
                    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT fk_attachments_task FOREIGN KEY (task_id)     REFERENCES tasks(id) ON DELETE CASCADE,
                    CONSTRAINT fk_attachments_user FOREIGN KEY (uploaded_by) REFERENCES users(id) ON DELETE SET NULL
                ) ENGINE=InnoDB
                """
        };

        try (Statement st = conn.createStatement()) {
            for (String ddl : ddlStatements) {
                st.executeUpdate(ddl);
            }
        }
    }

    public synchronized void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
                // з'єднання вже недійсне
            }
            connection = null;
        }
    }
}