package com.projectmanager.view;

import com.projectmanager.controller.ProjectController;
import com.projectmanager.model.Project;
import com.projectmanager.model.ProjectMember;
import com.projectmanager.model.User;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;

<<<<<<< HEAD
/** Команда проєкту: менеджер додає учасників за поштою й видаляє їх; решта лише бачить склад команди. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
final class MembersDialog extends JDialog {

    private final Project project;
    private final boolean manager;
    private final ProjectController controller;
    private final DefaultListModel<ProjectMember> model = new DefaultListModel<>();
    private final JList<ProjectMember> list = new JList<>(model);
    private final JTextField emailField = new JTextField(24);

    private MembersDialog(Window owner, Project project, boolean manager, User currentUser,
                          ProjectController controller) {
        super(owner, "Команда проєкту «" + project.getName() + "»", ModalityType.APPLICATION_MODAL);
        this.project = project;
        this.manager = manager;
        this.controller = controller;

        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(460, 220));

        JPanel south = new JPanel(new BorderLayout(0, 6));
        south.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        if (manager) {
            JButton add = new JButton("Додати за поштою");
            add.addActionListener(e -> addMember());
            JButton remove = new JButton("Видалити вибраного");
            remove.addActionListener(e -> removeSelected());
            emailField.addActionListener(e -> addMember());

            JPanel addRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            addRow.add(new JLabel("Email:"));
            addRow.add(emailField);
            addRow.add(add);
            JPanel removeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            removeRow.add(remove);
            south.add(addRow, BorderLayout.NORTH);
            south.add(removeRow, BorderLayout.CENTER);
        } else {
            JLabel note = new JLabel("<html>Додавати учасників може лише менеджер проєкту.<br>"
                    + "Ваша пошта для додавання до команд: <b>" + Theme.html(currentUser.getEmail()) + "</b></html>");
            note.setForeground(Theme.MUTED);
            south.add(note, BorderLayout.CENTER);
        }

        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(BorderFactory.createEmptyBorder(14, 14, 8, 14));
        content.add(new JLabel(manager
                ? "Ви менеджер проєкту. Додайте колегу за корпоративною поштою — він має хоча б раз увійти в застосунок."
                : "Учасники проєкту:"), BorderLayout.NORTH);
        content.add(scroll, BorderLayout.CENTER);
        content.add(south, BorderLayout.SOUTH);

        JButton close = new JButton("Закрити");
        close.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttons.add(close);

        setLayout(new BorderLayout());
        add(content, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        reload();
        pack();
        setLocationRelativeTo(owner);
    }

    private void reload() {
        model.clear();
        for (ProjectMember member : controller.listMembers(project)) {
            model.addElement(member);
        }
    }

    private void addMember() {
        if (controller.addMember(project, emailField.getText())) {
            emailField.setText("");
            reload();
        }
    }

    private void removeSelected() {
        ProjectMember selected = list.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Оберіть учасника у списку.", "Команда", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Видалити «" + selected.getUser().getFullName() + "» з проєкту?\nЙого завдання стануть непризначеними.",
                "Видалення учасника", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer == JOptionPane.YES_OPTION && controller.removeMember(project, selected.getUser())) {
            reload();
        }
    }

    static void show(Component owner, Project project, boolean manager, User currentUser, ProjectController controller) {
        new MembersDialog(SwingUtilities.getWindowAncestor(owner), project, manager, currentUser, controller)
                .setVisible(true);
    }
}
