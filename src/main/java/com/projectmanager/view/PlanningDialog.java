package com.projectmanager.view;

import com.projectmanager.controller.FileController;
import com.projectmanager.controller.ProjectController;
import com.projectmanager.model.Artifact;
import com.projectmanager.model.Iteration;
import com.projectmanager.model.Methodology;
import com.projectmanager.model.Project;
import com.projectmanager.model.RupPhase;
import com.projectmanager.model.Version;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;

<<<<<<< HEAD
/**
 * Планування для Agile та RUP. Вкладка 0 — спринти/ітерації, вкладка 1 — релізи та їхні виконувані файли (артефакти).
 */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
final class PlanningDialog extends JDialog {

    static final int TAB_ITERATIONS = 0;
    static final int TAB_RELEASES = 1;

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final Project project;
    private final boolean manager;
    private final ProjectController controller;
    private final FileController files;
    private final Methodology methodology;

    private final DefaultListModel<Iteration> iterationModel = new DefaultListModel<>();
    private final JTextField iterationName = new JTextField(14);
    private final JComboBox<RupPhase> phaseBox = new JComboBox<>(RupPhase.values());
    private final JTextField startField = new JTextField(8);
    private final JTextField endField = new JTextField(8);
    private final JLabel iterationError = new JLabel(" ");

    private final DefaultListModel<Version> versionModel = new DefaultListModel<>();
    private final JList<Version> versionList = new JList<>(versionModel);
    private final DefaultListModel<Artifact> artifactModel = new DefaultListModel<>();
    private final JList<Artifact> artifactList = new JList<>(artifactModel);
    private final JTextField versionName = new JTextField(12);

    private PlanningDialog(Window owner, Project project, boolean manager, ProjectController controller,
                           FileController files, int initialTab) {
        super(owner, project.getMethodology().getIterationPlural() + " та релізи — " + project.getName(),
                ModalityType.APPLICATION_MODAL);
        this.project = project;
        this.manager = manager;
        this.controller = controller;
        this.files = files;
        this.methodology = project.getMethodology();

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab(methodology.getIterationPlural(), buildIterationsTab());
        tabs.addTab("Релізи та артефакти", buildReleasesTab());
        tabs.setSelectedIndex(initialTab);

        JButton close = new JButton("Закрити");
        close.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttons.add(close);

        setLayout(new BorderLayout());
        add(tabs, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        reloadIterations();
        reloadVersions();
        pack();
        setLocationRelativeTo(owner);
    }

<<<<<<< HEAD
    // ------------------------------------------------------------ ітерації
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96

    private JPanel buildIterationsTab() {
        JList<Iteration> list = new JList<>(iterationModel);
        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(700, 220));

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));
        panel.add(new JLabel(methodology.strictTimeboxes()
                ? "Спринти мають жорсткі дати й не можуть перетинатися."
                : "Кожна ітерація RUP належить до однієї з фаз проєкту."), BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout());
        if (manager) {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
            row.add(new JLabel("Назва"));
            row.add(iterationName);
            if (methodology.usesPhases()) {
                phaseBox.setRenderer(new DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(JList<?> l, Object value, int index,
                                                                  boolean selected, boolean focus) {
                        super.getListCellRendererComponent(l, value, index, selected, focus);
                        setText(value instanceof RupPhase p ? p.getTitle() : "");
                        return this;
                    }
                });
                row.add(new JLabel("Фаза"));
                row.add(phaseBox);
            }
            row.add(new JLabel("Початок"));
            row.add(startField);
            row.add(new JLabel("Кінець"));
            row.add(endField);
            JButton create = new JButton("Створити");
            create.addActionListener(e -> createIteration());
            row.add(create);
            iterationError.setForeground(Theme.ERROR);
            south.add(row, BorderLayout.CENTER);
            south.add(iterationError, BorderLayout.SOUTH);
        } else {
            JLabel note = new JLabel("Створювати " + methodology.getIterationPlural().toLowerCase() + " може лише менеджер проєкту.");
            note.setForeground(Theme.MUTED);
            south.add(note, BorderLayout.CENTER);
        }
        panel.add(south, BorderLayout.SOUTH);
        return panel;
    }

    private void reloadIterations() {
        iterationModel.clear();
        List<Iteration> iterations = controller.listIterations(project);
        iterations.forEach(iterationModel::addElement);
        iterationName.setText(methodology.getIterationTitle() + " " + (iterations.size() + 1));
        LocalDate start = iterations.isEmpty() ? LocalDate.now()
                : iterations.get(iterations.size() - 1).getEndDate().plusDays(1);
        startField.setText(start.format(DATE));
        endField.setText(start.plusDays(13).format(DATE));
    }

    private void createIteration() {
        iterationError.setText(" ");
        LocalDate start;
        LocalDate end;
        try {
            start = LocalDate.parse(startField.getText().trim(), DATE);
            end = LocalDate.parse(endField.getText().trim(), DATE);
        } catch (DateTimeParseException e) {
            iterationError.setText("Дати вводьте у форматі дд.мм.рррр");
            return;
        }
        RupPhase phase = methodology.usesPhases() ? (RupPhase) phaseBox.getSelectedItem() : null;
        if (controller.createIteration(project, iterationName.getText(), phase, start, end).isPresent()) {
            reloadIterations();
        }
    }

<<<<<<< HEAD
    // ------------------------------------------------------------ релізи та артефакти
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96

    private JPanel buildReleasesTab() {
        versionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        versionList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                reloadArtifacts();
            }
        });
        artifactList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane versionScroll = new JScrollPane(versionList);
        versionScroll.setBorder(BorderFactory.createTitledBorder("Версії (від найновішої)"));
        JScrollPane artifactScroll = new JScrollPane(artifactList);
        artifactScroll.setBorder(BorderFactory.createTitledBorder("Виконувані файли обраної версії"));

        JPanel lists = new JPanel(new GridLayout(1, 2, 10, 0));
        lists.setPreferredSize(new Dimension(760, 250));
        lists.add(versionScroll);
        lists.add(artifactScroll);

        JPanel versionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        if (manager) {
            versionRow.add(new JLabel("Нова версія"));
            versionRow.add(versionName);
            JButton create = new JButton("Створити реліз");
            create.addActionListener(e -> createVersion());
            versionRow.add(create);
        } else {
            JLabel note = new JLabel("Створювати версії може лише менеджер проєкту.");
            note.setForeground(Theme.MUTED);
            versionRow.add(note);
        }

        JPanel fileRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        JButton upload = new JButton("Завантажити файл у версію…");
        upload.addActionListener(e -> uploadArtifact());
        JButton save = new JButton("Зберегти на комп'ютер…");
        save.addActionListener(e -> downloadArtifact());
        JButton delete = new JButton("Видалити файл");
        delete.addActionListener(e -> deleteArtifact());
        fileRow.add(upload);
        fileRow.add(save);
        fileRow.add(delete);

        JPanel south = new JPanel(new BorderLayout());
        south.add(versionRow, BorderLayout.NORTH);
        south.add(fileRow, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));
        panel.add(new JLabel("Релізи накопичуються; до кожної версії можна завантажити виконувані файли, а колеги — скачати їх."),
                BorderLayout.NORTH);
        panel.add(lists, BorderLayout.CENTER);
        panel.add(south, BorderLayout.SOUTH);
        return panel;
    }

    private void reloadVersions() {
        Version previous = versionList.getSelectedValue();
        versionModel.clear();
        List<Version> versions = controller.listVersions(project);
        versions.forEach(versionModel::addElement);
        if (previous != null) {
            for (int i = 0; i < versionModel.size(); i++) {
                if (versionModel.get(i).getId().equals(previous.getId())) {
                    versionList.setSelectedIndex(i);
                    return;
                }
            }
        }
        if (!versions.isEmpty()) {
            versionList.setSelectedIndex(0);
        } else {
            reloadArtifacts();
        }
    }

    private void reloadArtifacts() {
        artifactModel.clear();
        Version version = versionList.getSelectedValue();
        if (version != null) {
            files.listArtifacts(project, version).forEach(artifactModel::addElement);
        }
    }

    private void createVersion() {
        if (controller.createVersion(project, versionName.getText()).isPresent()) {
            versionName.setText("");
            reloadVersions();
        }
    }

    private Version requireVersion() {
        Version version = versionList.getSelectedValue();
        if (version == null) {
            JOptionPane.showMessageDialog(this, "Спершу оберіть версію зі списку.", "Артефакти",
                    JOptionPane.INFORMATION_MESSAGE);
        }
        return version;
    }

    private Artifact requireArtifact() {
        Artifact artifact = artifactList.getSelectedValue();
        if (artifact == null) {
            JOptionPane.showMessageDialog(this, "Оберіть файл у правому списку.", "Артефакти",
                    JOptionPane.INFORMATION_MESSAGE);
        }
        return artifact;
    }

    private void uploadArtifact() {
        Version version = requireVersion();
        if (version == null) {
            return;
        }
        FileDialogs.chooseFileToUpload(this, "Виконуваний файл для версії " + version.getVersionName())
                .flatMap(path -> files.addArtifact(project, version, path))
                .ifPresent(a -> reloadArtifacts());
    }

    private void downloadArtifact() {
        Version version = versionList.getSelectedValue();
        Artifact artifact = version == null ? null : requireArtifact();
        if (version == null) {
            requireVersion();
        } else if (artifact != null) {
            FileDialogs.chooseTargetToSave(this, artifact.getFileName())
                    .ifPresent(target -> files.downloadArtifact(project, version, artifact, target));
        }
    }

    private void deleteArtifact() {
        Version version = versionList.getSelectedValue();
        Artifact artifact = version == null ? null : requireArtifact();
        if (version == null) {
            requireVersion();
            return;
        }
        if (artifact == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Видалити файл «" + artifact.getFileName() + "»?",
                "Видалення файлу", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer == JOptionPane.YES_OPTION && files.deleteArtifact(project, version, artifact)) {
            reloadArtifacts();
        }
    }

    static void show(Component owner, Project project, boolean manager, ProjectController controller,
                     FileController files, int initialTab) {
        new PlanningDialog(SwingUtilities.getWindowAncestor(owner), project, manager, controller, files, initialTab)
                .setVisible(true);
    }
}
