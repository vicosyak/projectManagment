package com.projectmanager.view;

import com.projectmanager.controller.FileController;
import com.projectmanager.model.Attachment;
import com.projectmanager.model.Project;
import com.projectmanager.model.Task;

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
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;

<<<<<<< HEAD
/** Деталі завдання та його вкладені файли: додати, зберегти на комп'ютер, видалити. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
final class TaskDetailsDialog extends JDialog {

    private final Project project;
    private final Task task;
    private final FileController files;
    private final DefaultListModel<Attachment> model = new DefaultListModel<>();
    private final JList<Attachment> list = new JList<>(model);

    private TaskDetailsDialog(Window owner, Project project, Task task, FileController files) {
        super(owner, "Завдання #" + task.getId(), ModalityType.APPLICATION_MODAL);
        this.project = project;
        this.task = task;
        this.files = files;

        JLabel info = new JLabel("<html><b>" + Theme.html(task.getTitle()) + "</b><br>"
                + "Статус: " + task.getStatus().getTitle() + "<br>"
                + "Пріоритет: " + Theme.priorityLabel(task.getPriority()) + "<br>"
                + "Виконавець: " + Theme.html(task.getAssigneeName() == null ? "не призначено" : task.getAssigneeName()) + "<br>"
                + (task.getIterationName() == null ? "" : "Ітерація: " + Theme.html(task.getIterationName()) + "<br>")
                + (task.getVersionName() == null ? "" : "Реліз: " + Theme.html(task.getVersionName()) + "<br>")
                + "</html>");

        JTextArea description = new JTextArea(task.getDescription().isBlank() ? "(без опису)" : task.getDescription(), 4, 46);
        description.setEditable(false);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        JScrollPane descriptionScroll = new JScrollPane(description);

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.add(info, BorderLayout.NORTH);
        top.add(descriptionScroll, BorderLayout.CENTER);

        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listScroll = new JScrollPane(list);
        listScroll.setPreferredSize(new Dimension(520, 130));
        listScroll.setBorder(BorderFactory.createTitledBorder("Вкладені файли"));

        JButton add = new JButton("Додати файл…");
        add.addActionListener(e -> addFile());
        JButton save = new JButton("Зберегти на комп'ютер…");
        save.addActionListener(e -> saveFile());
        JButton delete = new JButton("Видалити");
        delete.addActionListener(e -> deleteFile());
        JPanel fileButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        fileButtons.add(add);
        fileButtons.add(save);
        fileButtons.add(delete);

        JPanel filesPanel = new JPanel(new BorderLayout());
        filesPanel.add(listScroll, BorderLayout.CENTER);
        filesPanel.add(fileButtons, BorderLayout.SOUTH);

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setBorder(BorderFactory.createEmptyBorder(14, 14, 6, 14));
        content.add(top, BorderLayout.NORTH);
        content.add(filesPanel, BorderLayout.CENTER);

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
        this.files.listAttachments(project, task).forEach(model::addElement);
    }

    private void addFile() {
        FileDialogs.chooseFileToUpload(this, "Файл для завдання #" + task.getId())
                .flatMap(path -> files.addAttachment(project, task, path))
                .ifPresent(a -> reload());
    }

    private Attachment selected() {
        Attachment selected = list.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Оберіть файл у списку.", "Вкладення", JOptionPane.INFORMATION_MESSAGE);
        }
        return selected;
    }

    private void saveFile() {
        Attachment attachment = selected();
        if (attachment != null) {
            FileDialogs.chooseTargetToSave(this, attachment.getFileName())
                    .ifPresent(target -> files.downloadAttachment(project, task, attachment, target));
        }
    }

    private void deleteFile() {
        Attachment attachment = selected();
        if (attachment == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Видалити файл «" + attachment.getFileName() + "»?",
                "Видалення файлу", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer == JOptionPane.YES_OPTION && files.deleteAttachment(project, task, attachment)) {
            reload();
        }
    }

    static void show(Component owner, Project project, Task task, FileController files) {
        new TaskDetailsDialog(SwingUtilities.getWindowAncestor(owner), project, task, files).setVisible(true);
    }
}
