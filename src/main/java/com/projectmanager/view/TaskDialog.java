package com.projectmanager.view;

import com.projectmanager.model.Iteration;
import com.projectmanager.model.Methodology;
import com.projectmanager.model.Project;
import com.projectmanager.model.ProjectMember;
import com.projectmanager.model.Task;
import com.projectmanager.model.TaskPriority;
import com.projectmanager.model.User;
import com.projectmanager.model.Version;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

<<<<<<< HEAD
/**
 * Діалог створення або редагування завдання. Виконавцем можна обрати будь-кого з команди проєкту;
 * поля «Спринт/Ітерація» та «Реліз» показуються лише для методологій, які їх підтримують.
 */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
final class TaskDialog extends JDialog {

    record Form(String title, String description, TaskPriority priority,
                Integer assigneeId, Integer iterationId, Integer versionId) { }

    private final JTextField titleField = new JTextField(30);
    private final JTextArea descriptionArea = new JTextArea(5, 30);
    private final JComboBox<TaskPriority> priorityBox = new JComboBox<>(TaskPriority.values());
    private final JComboBox<Choice<User>> assigneeBox = new JComboBox<>();
    private final JComboBox<Choice<Iteration>> iterationBox = new JComboBox<>();
    private final JComboBox<Choice<Version>> versionBox = new JComboBox<>();
    private final JLabel errorLabel = new JLabel(" ");
    private Form result;

    private TaskDialog(Window owner, Project project, List<ProjectMember> members, List<Iteration> iterations,
                       List<Version> versions, User currentUser, Task existing, Integer defaultIterationId) {
        super(owner, existing == null ? "Нове завдання — " + project.getName()
                : "Редагування завдання #" + existing.getId(), ModalityType.APPLICATION_MODAL);
        Methodology methodology = project.getMethodology();

        priorityBox.setSelectedItem(existing == null ? TaskPriority.MEDIUM : existing.getPriority());
        priorityBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                setText(value instanceof TaskPriority p ? Theme.priorityLabel(p) : "");
                return this;
            }
        });
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        errorLabel.setForeground(Theme.ERROR);

        fillAssignees(members, currentUser, existing == null ? null : existing.getAssigneeId());
        fillIterations(iterations, existing == null ? defaultIterationId : existing.getIterationId());
        fillVersions(versions, existing == null ? null : existing.getVersionId());
        if (existing != null) {
            titleField.setText(existing.getTitle());
            descriptionArea.setText(existing.getDescription());
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        int row = 0;
        addRow(form, row++, "Назва", titleField);
        addRow(form, row++, "Опис", new JScrollPane(descriptionArea));
        addRow(form, row++, "Пріоритет", priorityBox);
        addRow(form, row++, "Виконавець", assigneeBox);
        if (methodology.usesIterations()) {
            addRow(form, row++, methodology.getIterationTitle(), iterationBox);
        }
        if (methodology.usesReleases()) {
            addRow(form, row++, "Реліз", versionBox);
        }
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 1; c.gridy = row; c.anchor = GridBagConstraints.WEST; c.insets = new Insets(4, 0, 0, 0);
        form.add(errorLabel, c);

        JButton ok = new JButton(existing == null ? "Створити" : "Зберегти");
        JButton cancel = new JButton("Скасувати");
        ok.addActionListener(e -> submit());
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttons.add(cancel);
        buttons.add(ok);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(ok);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
        setLocationRelativeTo(owner);
    }

    private void fillAssignees(List<ProjectMember> members, User currentUser, Integer selectedId) {
        DefaultComboBoxModel<Choice<User>> model = new DefaultComboBoxModel<>();
        model.addElement(new Choice<>("Не призначено", null));
        Choice<User> selected = model.getElementAt(0);
        for (ProjectMember member : members) {
            User user = member.getUser();
            String label = user.getFullName() + " (" + user.getEmail() + ")"
                    + (user.getId().equals(currentUser.getId()) ? " — ви" : "");
            Choice<User> choice = new Choice<>(label, user);
            model.addElement(choice);
            if (selectedId != null && selectedId.equals(user.getId())) {
                selected = choice;
            }
        }
        assigneeBox.setModel(model);
        assigneeBox.setSelectedItem(selected);
    }

    private void fillIterations(List<Iteration> iterations, Integer selectedId) {
        DefaultComboBoxModel<Choice<Iteration>> model = new DefaultComboBoxModel<>();
        model.addElement(new Choice<>("Беклог (без прив'язки)", null));
        Choice<Iteration> selected = model.getElementAt(0);
        for (Iteration iteration : iterations) {
            Choice<Iteration> choice = new Choice<>(iteration.getDisplayName(), iteration);
            model.addElement(choice);
            if (selectedId != null && selectedId.equals(iteration.getId())) {
                selected = choice;
            }
        }
        iterationBox.setModel(model);
        iterationBox.setSelectedItem(selected);
    }

    private void fillVersions(List<Version> versions, Integer selectedId) {
        DefaultComboBoxModel<Choice<Version>> model = new DefaultComboBoxModel<>();
        model.addElement(new Choice<>("Без релізу", null));
        Choice<Version> selected = model.getElementAt(0);
        for (Version version : versions) {
            Choice<Version> choice = new Choice<>(version.getVersionName(), version);
            model.addElement(choice);
            if (selectedId != null && selectedId.equals(version.getId())) {
                selected = choice;
            }
        }
        versionBox.setModel(model);
        versionBox.setSelectedItem(selected);
    }

    private static void addRow(JPanel panel, int row, String label, JComponent field) {
        GridBagConstraints l = new GridBagConstraints();
        l.gridx = 0; l.gridy = row; l.anchor = GridBagConstraints.NORTHWEST; l.insets = new Insets(6, 0, 6, 12);
        panel.add(new JLabel(label), l);
        GridBagConstraints f = new GridBagConstraints();
        f.gridx = 1; f.gridy = row; f.weightx = 1; f.fill = GridBagConstraints.HORIZONTAL; f.insets = new Insets(6, 0, 6, 0);
        panel.add(field, f);
    }

    @SuppressWarnings("unchecked")
    private static <T> T valueOf(JComboBox<Choice<T>> box) {
        Object selected = box.getSelectedItem();
        return selected instanceof Choice<?> choice ? (T) choice.value() : null;
    }

    private void submit() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            errorLabel.setText("Вкажіть назву завдання");
            titleField.requestFocusInWindow();
            return;
        }
        User assignee = valueOf(assigneeBox);
        Iteration iteration = valueOf(iterationBox);
        Version version = valueOf(versionBox);
        result = new Form(title, descriptionArea.getText().trim(), (TaskPriority) priorityBox.getSelectedItem(),
                assignee == null ? null : assignee.getId(),
                iteration == null ? null : iteration.getId(),
                version == null ? null : version.getId());
        dispose();
    }

<<<<<<< HEAD
    /** existing == null — створення нового завдання, інакше редагування існуючого. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    static Optional<Form> show(Component owner, Project project, List<ProjectMember> members,
                               List<Iteration> iterations, List<Version> versions, User currentUser,
                               Task existing, Integer defaultIterationId) {
        TaskDialog dialog = new TaskDialog(SwingUtilities.getWindowAncestor(owner), project, members,
                iterations, versions, currentUser, existing, defaultIterationId);
        dialog.setVisible(true);
        return Optional.ofNullable(dialog.result);
    }
}
