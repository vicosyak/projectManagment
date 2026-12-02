package com.projectmanager.view;

import com.projectmanager.controller.BoardController;
import com.projectmanager.controller.BoardView;
import com.projectmanager.controller.FileController;
import com.projectmanager.controller.FileView;
import com.projectmanager.controller.ProjectController;
import com.projectmanager.controller.ProjectView;
import com.projectmanager.model.Iteration;
import com.projectmanager.model.Methodology;
import com.projectmanager.model.Project;
import com.projectmanager.model.ProjectMember;
import com.projectmanager.model.StoredFile;
import com.projectmanager.model.Task;
import com.projectmanager.model.TaskFilter;
import com.projectmanager.model.TaskStatus;
import com.projectmanager.model.User;
import com.projectmanager.model.Version;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.KeyboardFocusManager;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

<<<<<<< HEAD
/**
 * Головне вікно: вибір проєкту, команда, планування (Agile/RUP), Kanban-дошка та журнал сповіщень.
 * Одночасно є поданням для контролерів і спостерігачем (Observer) за картками.
 * Робочий простір налаштовується методологією проєкту.
 */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
public class MainFrame extends JFrame implements BoardView, ProjectView, FileView {

    private static final String BOARD = "board";
    private static final String EMPTY = "empty";
    private static final int MAX_NOTIFICATIONS = 100;
    private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("dd.MM");

    private final User currentUser;
    private final Runnable onLogout;

    private ProjectController projectController;
    private BoardController boardController;
    private FileController fileController;

    private final DefaultComboBoxModel<Project> projectModel = new DefaultComboBoxModel<>();
    private final JComboBox<Project> projectCombo = new JComboBox<>(projectModel);
    private final JLabel projectInfo = new JLabel(" ");
    private final JButton newProjectButton = new JButton("Новий проєкт");
    private final JButton teamButton = new JButton("Команда");
    private final JButton iterationsButton = new JButton("Спринти");
    private final JButton releasesButton = new JButton("Релізи та артефакти");
    private final JButton structureButton = new JButton("Структура");
    private final JButton newTaskButton = new JButton("Нове завдання");
    private final JButton refreshButton = new JButton("Оновити");

    private final JLabel methodologyInfo = new JLabel(" ");
    private final JLabel filterLabel = new JLabel("Показати:");
    private final DefaultComboBoxModel<Choice<TaskFilter>> filterModel = new DefaultComboBoxModel<>();
    private final JComboBox<Choice<TaskFilter>> filterCombo = new JComboBox<>(filterModel);
    private final JLabel metricsLabel = new JLabel(" ");

    private final JLabel emptyLabel = new JLabel("", SwingConstants.CENTER);
    private final BoardPanel boardPanel = new BoardPanel();
    private final CardLayout centerLayout = new CardLayout();
    private final JPanel centerPanel = new JPanel(centerLayout);
    private final DefaultListModel<String> notifications = new DefaultListModel<>();

    private Project activeProject;
    private Integer preferredProjectId;
    private TaskFilter desiredFilter;
    private final Map<Integer, Iteration> iterationsById = new HashMap<>();
    private boolean updatingCombo;
    private boolean updatingFilter;

    public MainFrame(User currentUser, Runnable onLogout) {
        super("Project Manager");
        this.currentUser = currentUser;
        this.onLogout = onLogout;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        boardPanel.setCurrentUserId(currentUser.getId());
        boardPanel.setListener(new BoardPanel.Listener() {
            @Override public void onMoveRequested(Task task, TaskStatus target) {
                if (activeProject != null && boardController.handleDragAndDrop(activeProject, task, target)) {
                    reloadBoard();
                }
            }
            @Override public void onTaskOpened(Task task) {
                showTaskDetails(task);
            }
            @Override public void onEditRequested(Task task) {
                editTask(task);
            }
        });

        buildUi();
        installShortcuts();
        addNotification("Вхід виконано: " + currentUser.getFullName());

        setSize(1120, 760);
        setMinimumSize(new Dimension(860, 560));
        setLocationRelativeTo(null);
    }

    public void setControllers(ProjectController projectController, BoardController boardController,
                               FileController fileController) {
        this.projectController = projectController;
        this.boardController = boardController;
        this.fileController = fileController;
    }

<<<<<<< HEAD
    /** Завантажує проєкти користувача та дошку обраного проєкту. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    public void loadInitialData() {
        refreshProjects(null);
    }

<<<<<<< HEAD
    // ------------------------------------------------------------------ побудова інтерфейсу
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96

    private void buildUi() {
        projectCombo.setPrototypeDisplayValue(new Project("Прототип назви проєкту довжини", "", Methodology.KANBAN, 1));
        projectCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                setText(value instanceof Project p ? p.getName() + "  ·  " + p.getMethodology().getTitle() : "Немає проєктів");
                return this;
            }
        });
        projectCombo.addActionListener(e -> {
            if (updatingCombo) {
                return;
            }
            activeProject = (Project) projectCombo.getSelectedItem();
            desiredFilter = null;
            onProjectChanged();
        });
        filterCombo.addActionListener(e -> {
            if (updatingFilter) {
                return;
            }
            desiredFilter = currentFilter();
            reloadBoard();
        });
        projectInfo.setForeground(Theme.MUTED);
        methodologyInfo.setForeground(Theme.MUTED);
        metricsLabel.setForeground(Theme.MUTED);

        newProjectButton.addActionListener(e -> createProject());
        teamButton.addActionListener(e -> openTeam());
        iterationsButton.addActionListener(e -> openPlanning(PlanningDialog.TAB_ITERATIONS));
        releasesButton.addActionListener(e -> openPlanning(PlanningDialog.TAB_RELEASES));
        structureButton.addActionListener(e -> showStructure());
        newTaskButton.addActionListener(e -> createTask());
        refreshButton.addActionListener(e -> refreshProjects(null));
        newTaskButton.setToolTipText("Ctrl+N");
        refreshButton.setToolTipText("F5");

        JPanel projectRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        projectRow.setOpaque(false);
        projectRow.add(new JLabel("Проєкт:"));
        projectRow.add(projectCombo);
        projectRow.add(projectInfo);

        JLabel userLabel = new JLabel(currentUser.getFullName() + "  (" + currentUser.getEmail() + ")");
        userLabel.setForeground(Theme.MUTED);
        JButton logoutButton = new JButton("Вийти");
        logoutButton.addActionListener(e -> logout());
        JPanel userRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        userRow.setOpaque(false);
        userRow.add(userLabel);
        userRow.add(logoutButton);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.add(projectRow, BorderLayout.WEST);
        topRow.add(userRow, BorderLayout.EAST);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actionRow.setOpaque(false);
        actionRow.add(newProjectButton);
        actionRow.add(teamButton);
        actionRow.add(iterationsButton);
        actionRow.add(releasesButton);
        actionRow.add(structureButton);
        actionRow.add(newTaskButton);
        actionRow.add(refreshButton);

        JPanel methodologyRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 2));
        methodologyRow.setOpaque(false);
        methodologyRow.add(methodologyInfo);

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filterRow.setOpaque(false);
        filterRow.add(filterLabel);
        filterRow.add(filterCombo);
        filterRow.add(metricsLabel);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));
        header.add(topRow);
        header.add(actionRow);
        header.add(methodologyRow);
        header.add(filterRow);

        emptyLabel.setFont(Theme.COLUMN_FONT);
        emptyLabel.setForeground(Theme.MUTED);
        JPanel emptyPanel = new JPanel(new BorderLayout());
        emptyPanel.setBackground(Theme.BOARD_BG);
        emptyPanel.add(emptyLabel, BorderLayout.CENTER);

        centerPanel.add(boardPanel, BOARD);
        centerPanel.add(emptyPanel, EMPTY);
        centerLayout.show(centerPanel, EMPTY);

        JList<String> notificationList = new JList<>(notifications);
        notificationList.setFont(Theme.BODY_FONT);
        JScrollPane notificationScroll = new JScrollPane(notificationList);
        notificationScroll.setPreferredSize(new Dimension(100, 96));
        notificationScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER), "Сповіщення"));

        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(notificationScroll, BorderLayout.SOUTH);
        applyMethodologyUi();
    }

    private void installShortcuts() {
        JComponent root = getRootPane();
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "refresh");
        root.getActionMap().put("refresh", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { refreshProjects(null); }
        });
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_N, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()), "newTask");
        root.getActionMap().put("newTask", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                if (activeProject != null) {
                    createTask();
                }
            }
        });
    }

<<<<<<< HEAD
    // ------------------------------------------------------------------ налаштування під методологію
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96

    private boolean isManager() {
        return activeProject != null && currentUser.getId() == activeProject.getManagerId();
    }

    private boolean usesIterations() {
        return activeProject != null && activeProject.getMethodology().usesIterations();
    }

<<<<<<< HEAD
    /** Kanban: потік карток із WIP-лімітом. Agile/RUP: вибір спринту/ітерації та кнопка планування й релізів. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    private void applyMethodologyUi() {
        boolean hasProject = activeProject != null;
        boolean planning = usesIterations();
        newTaskButton.setEnabled(hasProject);
        structureButton.setEnabled(hasProject);
        teamButton.setEnabled(hasProject);
        iterationsButton.setVisible(planning);
        releasesButton.setVisible(planning);
        filterLabel.setVisible(planning);
        filterCombo.setVisible(planning);
        if (planning) {
            iterationsButton.setText(activeProject.getMethodology().getIterationPlural());
            filterLabel.setText(activeProject.getMethodology().getIterationTitle() + ":");
        }
        boardPanel.setMethodology(hasProject ? activeProject.getMethodology() : null);
        methodologyInfo.setText(hasProject ? activeProject.getMethodology().getDescription() : " ");
        projectInfo.setText(hasProject
                ? "менеджер: " + activeProject.getManagerName() + " · ваша роль: " + (isManager() ? "менеджер" : "учасник")
                : " ");
        emptyLabel.setText("<html><div style='text-align:center'>У вас ще немає проєктів.<br>"
                + "Створіть власний кнопкою «Новий проєкт» або попросіть менеджера додати вас за поштою<br><b>"
                + Theme.html(currentUser.getEmail()) + "</b></div></html>");
        metricsLabel.setText(" ");
    }

    private void onProjectChanged() {
        applyMethodologyUi();
        loadFilterChoices();
        reloadBoard();
    }

    private TaskFilter currentFilter() {
        if (!usesIterations()) {
            return TaskFilter.all();
        }
        Object selected = filterCombo.getSelectedItem();
        if (selected instanceof Choice<?> choice && choice.value() instanceof TaskFilter filter) {
            return filter;
        }
        return TaskFilter.all();
    }

<<<<<<< HEAD
    /** Заповнює список «Усі / Беклог / ітерації»; за замовчуванням обирає ітерацію, що йде сьогодні. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    private void loadFilterChoices() {
        updatingFilter = true;
        try {
            filterModel.removeAllElements();
            iterationsById.clear();
            if (!usesIterations()) {
                return;
            }
            Choice<TaskFilter> all = new Choice<>("Усі завдання", TaskFilter.all());
            Choice<TaskFilter> backlog = new Choice<>("Беклог (без прив'язки)", TaskFilter.backlog());
            filterModel.addElement(all);
            filterModel.addElement(backlog);

            Choice<TaskFilter> selected = null;
            Choice<TaskFilter> current = null;
            LocalDate today = LocalDate.now();
            for (Iteration iteration : projectController.listIterations(activeProject)) {
                iterationsById.put(iteration.getId(), iteration);
                Choice<TaskFilter> choice = new Choice<>(iteration.getDisplayName(), TaskFilter.iteration(iteration.getId()));
                filterModel.addElement(choice);
                if (desiredFilter != null && desiredFilter.equals(choice.value())) {
                    selected = choice;
                }
                if (current == null && iteration.isActiveOn(today)) {
                    current = choice;
                }
            }
            if (selected == null && desiredFilter != null) {
                if (desiredFilter.equals(backlog.value())) {
                    selected = backlog;
                } else if (desiredFilter.equals(all.value())) {
                    selected = all;
                }
            }
            if (selected == null) {
                selected = current != null ? current : all;
            }
            filterModel.setSelectedItem(selected);
            desiredFilter = (TaskFilter) selected.value();
        } finally {
            updatingFilter = false;
        }
    }

    private void updateMetrics(Map<TaskStatus, List<Task>> columns) {
        int total = 0;
        for (List<Task> list : columns.values()) {
            total += list.size();
        }
        int done = columns.getOrDefault(TaskStatus.DONE, List.of()).size();
        String progress = "завдань: " + total + " · виконано: " + done
                + (total > 0 ? " (" + done * 100 / total + "%)" : "");

        TaskFilter filter = currentFilter();
        if (usesIterations() && filter.mode() == TaskFilter.Mode.ITERATION) {
            Iteration iteration = iterationsById.get(filter.iterationId());
            if (iteration != null) {
                LocalDate today = LocalDate.now();
                String timing = iteration.isFinishedOn(today) ? "завершено"
                        : iteration.isActiveOn(today) ? "залишилось " + iteration.daysLeft(today) + " дн."
                        : "розпочнеться " + iteration.getStartDate().format(SHORT_DATE);
                progress = iteration.getStartDate().format(SHORT_DATE) + "–" + iteration.getEndDate().format(SHORT_DATE)
                        + " · " + timing + " · " + progress;
            }
        }
        metricsLabel.setText(progress);
    }

<<<<<<< HEAD
    // ------------------------------------------------------------------ дії користувача
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96

    private void createProject() {
        ProjectDialog.show(this).ifPresent(form ->
                projectController.createProject(form.name(), form.description(), form.methodology())
                        .ifPresent(project -> refreshProjects(project.getId())));
    }

    private void showStructure() {
        if (activeProject != null) {
            boardController.loadStructure(activeProject).ifPresent(root -> StructureDialog.show(this, root));
        }
    }

    private void openTeam() {
        if (activeProject == null) {
            return;
        }
        MembersDialog.show(this, activeProject, isManager(), currentUser, projectController);
        reloadBoard();
    }

    private void openPlanning(int tab) {
        if (!usesIterations()) {
            return;
        }
        PlanningDialog.show(this, activeProject, isManager(), projectController, fileController, tab);
        loadFilterChoices();
        reloadBoard();
    }

    private void createTask() {
        if (activeProject == null) {
            return;
        }
        List<ProjectMember> members = projectController.listMembers(activeProject);
        List<Iteration> iterations = projectController.listIterations(activeProject);
        List<Version> versions = projectController.listVersions(activeProject);
        TaskFilter filter = currentFilter();
        Integer defaultIteration = filter.mode() == TaskFilter.Mode.ITERATION ? filter.iterationId() : null;

        TaskDialog.show(this, activeProject, members, iterations, versions, currentUser, null, defaultIteration)
                .ifPresent(form -> {
                    try {
                        Task task = Task.builder(activeProject.getId(), form.title())
                                .description(form.description())
                                .priority(form.priority())
                                .assigneeId(form.assigneeId())
                                .iterationId(form.iterationId())
                                .versionId(form.versionId())
                                .build();
                        boardController.createTask(activeProject, task).ifPresent(created -> {
                            addNotification("Створено завдання #" + created.getId() + " «" + created.getTitle() + "»");
                            reloadBoard();
                        });
                    } catch (IllegalArgumentException e) {
                        showError(e.getMessage());
                    }
                });
    }

    private void editTask(Task task) {
        if (activeProject == null) {
            return;
        }
        List<ProjectMember> members = projectController.listMembers(activeProject);
        List<Iteration> iterations = projectController.listIterations(activeProject);
        List<Version> versions = projectController.listVersions(activeProject);

        TaskDialog.show(this, activeProject, members, iterations, versions, currentUser, task, null)
                .ifPresent(form -> {
                    try {
                        task.setTitle(form.title());
                        task.setDescription(form.description());
                        task.setPriority(form.priority());
                        task.setAssigneeId(form.assigneeId());
                        task.setIterationId(form.iterationId());
                        task.setVersionId(form.versionId());
                        if (boardController.updateTask(activeProject, task)) {
                            addNotification("Оновлено завдання #" + task.getId() + " «" + task.getTitle() + "»");
                        }
                    } catch (IllegalArgumentException e) {
                        showError(e.getMessage());
                    }
                    reloadBoard();
                });
    }

    private void logout() {
        onLogout.run();
        dispose();
    }

    private void showTaskDetails(Task task) {
        if (activeProject == null) {
            return;
        }
        TaskDetailsDialog.show(this, activeProject, task, fileController);
        reloadBoard();
    }

<<<<<<< HEAD
    // ------------------------------------------------------------------ оновлення даних
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96

    private void refreshProjects(Integer selectId) {
        Integer previousId = activeProject == null ? null : activeProject.getId();
        preferredProjectId = selectId != null ? selectId : previousId;
        projectController.listProjects();
        Integer newId = activeProject == null ? null : activeProject.getId();
        if (!Objects.equals(previousId, newId)) {
            desiredFilter = null;
        }
        onProjectChanged();
    }

    private void reloadBoard() {
        if (activeProject == null) {
            boardPanel.setBoard(new EnumMap<>(TaskStatus.class));
            centerLayout.show(centerPanel, EMPTY);
        } else {
            centerLayout.show(centerPanel, BOARD);
            boardController.loadTasks(activeProject, currentFilter());
        }
    }

    private void addNotification(String text) {
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        notifications.add(0, time + "   " + text);
        if (notifications.size() > MAX_NOTIFICATIONS) {
            notifications.remove(notifications.size() - 1);
        }
    }

<<<<<<< HEAD
    // ------------------------------------------------------------------ BoardView / ProjectView / Observer
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96

    @Override
    public void renderBoard(Map<TaskStatus, List<Task>> columns) {
        boardPanel.setBoard(columns);
        updateMetrics(columns);
    }

    @Override
    public void renderProjects(List<Project> projects) {
        updatingCombo = true;
        try {
            projectModel.removeAllElements();
            Project selected = null;
            for (Project project : projects) {
                projectModel.addElement(project);
                if (preferredProjectId != null && preferredProjectId.equals(project.getId())) {
                    selected = project;
                }
            }
            if (selected == null && !projects.isEmpty()) {
                selected = projects.get(0);
            }
            projectModel.setSelectedItem(selected);
            activeProject = selected;
        } finally {
            updatingCombo = false;
        }
    }

    @Override
    public void onProjectCreated(Project project) {
        addNotification("Створено проєкт «" + project.getName() + "» (" + project.getMethodology().getTitle() + ")");
    }

    @Override
    public void onMemberAdded(Project project, User member) {
        addNotification("До проєкту «" + project.getName() + "» додано учасника " + member.getFullName());
    }

    @Override
    public void onMemberRemoved(Project project, User member) {
        addNotification("З проєкту «" + project.getName() + "» видалено учасника " + member.getFullName());
    }

    @Override
    public void onIterationCreated(Project project, Iteration iteration) {
        addNotification("Створено " + project.getMethodology().getIterationTitle().toLowerCase() + " «" + iteration.getName() + "»");
    }

    @Override
    public void onVersionCreated(Project project, Version version) {
        addNotification("Створено реліз " + version.getVersionName());
    }

    @Override
    public void onFileUploaded(String where, StoredFile file) {
        addNotification("Завантажено файл «" + file.getFileName() + "» " + where);
    }

    @Override
    public void onFileDownloaded(StoredFile file, Path target) {
        addNotification("Файл «" + file.getFileName() + "» збережено: " + target);
    }

    @Override
    public void onFileDeleted(String where, StoredFile file) {
        addNotification("Видалено файл «" + file.getFileName() + "» " + where);
    }

    @Override
    public void onStatusChanged(Task task, TaskStatus from, TaskStatus to) {
        addNotification("Завдання #" + task.getId() + " «" + task.getTitle() + "»: "
                + from.getTitle() + " → " + to.getTitle());
    }

<<<<<<< HEAD
    /** Повідомлення показується над активним вікном (діалогом, якщо він відкритий). */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    @Override
    public void showError(String message) {
        Window active = KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
        JOptionPane.showMessageDialog(active != null ? active : this, message,
                "Не вдалося виконати дію", JOptionPane.WARNING_MESSAGE);
    }
}
