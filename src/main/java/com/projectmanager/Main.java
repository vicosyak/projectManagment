package com.projectmanager;

import com.formdev.flatlaf.FlatLightLaf;
import com.projectmanager.controller.BoardController;
import com.projectmanager.controller.FileController;
import com.projectmanager.controller.LoginController;
import com.projectmanager.controller.ProjectController;
import com.projectmanager.dao.ArtifactRepository;
import com.projectmanager.dao.AttachmentRepository;
import com.projectmanager.dao.IterationRepository;
import com.projectmanager.dao.ProjectRepository;
import com.projectmanager.dao.TaskRepository;
import com.projectmanager.dao.UserRepository;
import com.projectmanager.dao.VersionRepository;
import com.projectmanager.model.User;
import com.projectmanager.service.AuthService;
import com.projectmanager.service.FileService;
import com.projectmanager.service.ProjectService;
import com.projectmanager.service.TaskService;
import com.projectmanager.view.LoginFrame;
import com.projectmanager.view.MainFrame;

import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Точка входу десктопного застосунку.
 * <p>
 * Порядок запуску:
 * <ol>
 *   <li>Встановлення FlatLightLaf (сучасний плаский L&amp;F для Swing).</li>
 *   <li>Перевірка підключення до MySQL; при невдачі — повідомлення і завершення.</li>
 *   <li>Відображення вікна авторизації.</li>
 * </ol>
 */
public class Main {

    private static final UserRepository      USERS       = new UserRepository();
    private static final ProjectRepository   PROJECTS    = new ProjectRepository();
    private static final IterationRepository ITERATIONS  = new IterationRepository();
    private static final VersionRepository   VERSIONS    = new VersionRepository();
    private static final TaskRepository      TASKS       = new TaskRepository();
    private static final AttachmentRepository ATTACHMENTS = new AttachmentRepository();
    private static final ArtifactRepository  ARTIFACTS   = new ArtifactRepository();

    public static void main(String[] args) {
        // FlatLaf потрібно налаштувати до будь-якого звернення до Swing
        FlatLightLaf.setup();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> DatabaseManager.getInstance().close()));
        SwingUtilities.invokeLater(Main::start);
    }

    private static void start() {
        try {
            DatabaseManager.getInstance().getConnection();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Не вдалося підключитися до MySQL:\n" + e.getMessage()
                            + "\n\nПеревірте, що сервер запущено, виконано database_schema.sql,"
                            + "\nа параметри в db.properties (url, user, password) коректні.",
                    "Помилка підключення", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
            return;
        }
        showLogin();
    }

    private static void showLogin() {
        LoginFrame frame = new LoginFrame();
        frame.setController(new LoginController(new AuthService(USERS), frame));
        frame.setOnSuccess(Main::showMain);
        frame.setVisible(true);
    }

    private static void showMain(User user) {
        MainFrame frame = new MainFrame(user, Main::showLogin);
        ProjectService projectService = new ProjectService(PROJECTS, USERS, ITERATIONS, VERSIONS);
        TaskService    taskService    = new TaskService(TASKS, PROJECTS, ITERATIONS, VERSIONS);
        FileService    fileService    = new FileService(ATTACHMENTS, ARTIFACTS, PROJECTS, VERSIONS);
        frame.setControllers(
                new ProjectController(projectService, frame, user),
                new BoardController(taskService, frame, user),
                new FileController(fileService, frame, user));
        frame.setVisible(true);
        frame.loadInitialData();
    }
}
