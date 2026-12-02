package com.projectmanager.view;

import com.projectmanager.model.Methodology;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.Optional;
import javax.swing.BorderFactory;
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
/** Діалог створення проєкту. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
final class ProjectDialog extends JDialog {

    record Form(String name, String description, Methodology methodology) { }

    private final JTextField nameField = new JTextField(28);
    private final JTextArea descriptionArea = new JTextArea(4, 28);
    private final JComboBox<Methodology> methodologyBox = new JComboBox<>(Methodology.values());
    private final JLabel errorLabel = new JLabel(" ");
    private final JLabel methodologyHint = new JLabel(" ");
    private Form result;

    private ProjectDialog(Window owner) {
        super(owner, "Новий проєкт", ModalityType.APPLICATION_MODAL);

        methodologyBox.setSelectedItem(Methodology.KANBAN);
        methodologyBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                setText(value instanceof Methodology m ? m.getTitle() : "");
                return this;
            }
        });
        methodologyBox.addActionListener(e -> updateHint());
        methodologyHint.setForeground(Theme.MUTED);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        errorLabel.setForeground(Theme.ERROR);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        addRow(form, 0, "Назва", nameField);
        addRow(form, 1, "Опис", new JScrollPane(descriptionArea));
        addRow(form, 2, "Методологія", methodologyBox);
        GridBagConstraints hint = new GridBagConstraints();
        hint.gridx = 1; hint.gridy = 3; hint.anchor = GridBagConstraints.WEST;
        form.add(methodologyHint, hint);
        updateHint();
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 1; c.gridy = 4; c.anchor = GridBagConstraints.WEST; c.insets = new Insets(4, 0, 0, 0);
        form.add(errorLabel, c);

        JButton ok = new JButton("Створити");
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

    private static void addRow(JPanel panel, int row, String label, JComponent field) {
        GridBagConstraints l = new GridBagConstraints();
        l.gridx = 0; l.gridy = row; l.anchor = GridBagConstraints.NORTHWEST; l.insets = new Insets(6, 0, 6, 12);
        panel.add(new JLabel(label), l);
        GridBagConstraints f = new GridBagConstraints();
        f.gridx = 1; f.gridy = row; f.weightx = 1; f.fill = GridBagConstraints.HORIZONTAL; f.insets = new Insets(6, 0, 6, 0);
        panel.add(field, f);
    }

    private void updateHint() {
        Methodology m = (Methodology) methodologyBox.getSelectedItem();
        methodologyHint.setText(m == null ? " "
                : "<html><div style='width:330px'>" + Theme.html(m.getDescription()) + "</div></html>");
    }

    private void submit() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            errorLabel.setText("Вкажіть назву проєкту");
            nameField.requestFocusInWindow();
            return;
        }
        result = new Form(name, descriptionArea.getText().trim(), (Methodology) methodologyBox.getSelectedItem());
        dispose();
    }

    static Optional<Form> show(Component owner) {
        ProjectDialog dialog = new ProjectDialog(SwingUtilities.getWindowAncestor(owner));
        dialog.setVisible(true);
        return Optional.ofNullable(dialog.result);
    }
}
