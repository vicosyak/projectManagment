package com.projectmanager.view;

import com.projectmanager.model.TaskStatus;
<<<<<<< HEAD
import com.projectmanager.model.CompositeNode;
import com.projectmanager.model.ProjectComponent;
import com.projectmanager.model.TaskLeaf;
=======
import com.projectmanager.pattern.CompositeNode;
import com.projectmanager.pattern.ProjectComponent;
import com.projectmanager.pattern.TaskLeaf;
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTree;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;

<<<<<<< HEAD
/** Дерево «проєкт → ітерації → завдання» з прогресом кожного рівня (відображення структури Composite). */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
final class StructureDialog extends JDialog {

    private StructureDialog(Window owner, ProjectComponent root) {
        super(owner, "Структура проєкту", ModalityType.APPLICATION_MODAL);

        JScrollPane scroll = new JScrollPane(buildTree(root));
        scroll.setPreferredSize(new Dimension(680, 440));

        JLabel hint = new JLabel("Прогрес кожного рівня підсумовується з вкладених завдань: виконано / усього.");
        hint.setForeground(Theme.MUTED);

        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        content.add(hint, BorderLayout.NORTH);
        content.add(scroll, BorderLayout.CENTER);

        JButton close = new JButton("Закрити");
        close.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttons.add(close);

        setLayout(new BorderLayout());
        add(content, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
        setLocationRelativeTo(owner);
    }

<<<<<<< HEAD
    /** Перетворює дерево Composite на модель JTree й розгортає всі вузли. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    static JTree buildTree(ProjectComponent root) {
        JTree tree = new JTree(new DefaultTreeModel(toNode(root)));
        tree.setRootVisible(true);
        tree.setCellRenderer(new Renderer());
        tree.setRowHeight(22);
        for (int row = 0; row < tree.getRowCount(); row++) {
            tree.expandRow(row);
        }
        return tree;
    }

    private static DefaultMutableTreeNode toNode(ProjectComponent component) {
        DefaultMutableTreeNode node = new DefaultMutableTreeNode(component);
        for (ProjectComponent child : component.getChildren()) {
            node.add(toNode(child));
        }
        return node;
    }

    private static final class Renderer extends DefaultTreeCellRenderer {
        @Override
        public Component getTreeCellRendererComponent(JTree tree, Object value, boolean selected, boolean expanded,
                                                      boolean leaf, int row, boolean hasFocus) {
            super.getTreeCellRendererComponent(tree, value, selected, expanded, leaf, row, hasFocus);
            Object item = ((DefaultMutableTreeNode) value).getUserObject();
            if (item instanceof TaskLeaf taskLeaf) {
                TaskStatus status = taskLeaf.getTask().getStatus();
                setText(taskLeaf.getName() + "   [" + status.getTitle() + "]");
            } else if (item instanceof CompositeNode group) {
                setText(group.getName() + "   —   " + group.getDoneTasks() + " / " + group.getTotalTasks()
                        + "  (" + group.getProgressPercent() + "%)");
            }
            return this;
        }
    }

    static void show(Component owner, ProjectComponent root) {
        new StructureDialog(SwingUtilities.getWindowAncestor(owner), root).setVisible(true);
    }
}
