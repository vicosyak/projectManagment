package com.projectmanager.view;

import com.projectmanager.model.Methodology;
import com.projectmanager.model.Task;
import com.projectmanager.model.TaskStatus;

import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.datatransfer.StringSelection;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DragGestureEvent;
import java.awt.dnd.DragSource;
import java.awt.dnd.DragSourceAdapter;
import java.awt.dnd.DragSourceDropEvent;
import java.awt.dnd.InvalidDnDOperationException;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;

<<<<<<< HEAD
/** Kanban-дошка з трьома колонками. Картки можна перетягувати між колонками або переміщувати через контекстне меню. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
final class BoardPanel extends JPanel {

    interface Listener {
        void onMoveRequested(Task task, TaskStatus target);
        void onTaskOpened(Task task);
        void onEditRequested(Task task);
    }

    private final Map<TaskStatus, ColumnPanel> columns = new EnumMap<>(TaskStatus.class);
    private Listener listener;
    private Integer currentUserId;
    private Task draggedTask;
    private CardPanel selectedCard;

    BoardPanel() {
        super(new GridLayout(1, TaskStatus.values().length, 12, 0));
        setBackground(Theme.BOARD_BG);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        for (TaskStatus status : TaskStatus.values()) {
            ColumnPanel column = new ColumnPanel(status, () -> draggedTask, this::handleDrop);
            columns.put(status, column);
            add(column);
        }
    }

    void setListener(Listener listener) {
        this.listener = listener;
    }

    void setCurrentUserId(Integer currentUserId) {
        this.currentUserId = currentUserId;
    }

    /** Налаштовує колонки під методологію (ліміт WIP є лише в Kanban). */
    void setMethodology(Methodology methodology) {
        for (TaskStatus status : TaskStatus.values()) {
            columns.get(status).setWipLimit(methodology == null ? null : methodology.getWipLimit(status));
        }
    }

    void setBoard(Map<TaskStatus, List<Task>> data) {
        selectedCard = null;
        for (TaskStatus status : TaskStatus.values()) {
            List<CardPanel> cards = new ArrayList<>();
            for (Task task : data.getOrDefault(status, List.of())) {
                cards.add(createCard(task));
            }
            columns.get(status).setCards(cards);
        }
        revalidate();
        repaint();
    }

    private void handleDrop(Task task, TaskStatus target) {
        if (task.getStatus() == target || listener == null) {
            return;
        }
        listener.onMoveRequested(task, target);
    }

    private CardPanel createCard(Task task) {
        boolean mine = task.getAssigneeId() != null && task.getAssigneeId().equals(currentUserId);
        CardPanel card = new CardPanel(task, mine);
        card.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                select(card);
                showPopupIfTrigger(e, task);
            }
            @Override public void mouseReleased(MouseEvent e) { showPopupIfTrigger(e, task); }
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e) && listener != null) {
                    listener.onTaskOpened(task);
                }
            }
            @Override public void mouseEntered(MouseEvent e) { card.setHover(true); }
            @Override public void mouseExited(MouseEvent e)  { card.setHover(false); }
        });
        if (!GraphicsEnvironment.isHeadless()) {
            installDrag(card);
        }
        return card;
    }

    private void select(CardPanel card) {
        if (selectedCard != null) {
            selectedCard.setSelected(false);
        }
        selectedCard = card;
        card.setSelected(true);
    }

    private void showPopupIfTrigger(MouseEvent e, Task task) {
        if (e.isPopupTrigger()) {
            buildPopup(task).show(e.getComponent(), e.getX(), e.getY());
        }
    }

<<<<<<< HEAD
    /** У меню доступні лише переходи, які дозволяє поточний стан завдання (патерн State). */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    private JPopupMenu buildPopup(Task task) {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem edit = new JMenuItem("Редагувати / призначити виконавця…");
        edit.addActionListener(e -> {
            if (listener != null) {
                listener.onEditRequested(task);
            }
        });
        menu.add(edit);
        JMenuItem details = new JMenuItem("Деталі та вкладені файли…");
        details.addActionListener(e -> {
            if (listener != null) {
                listener.onTaskOpened(task);
            }
        });
        menu.add(details);
        menu.addSeparator();
        for (TaskStatus status : TaskStatus.values()) {
            JMenuItem item = new JMenuItem("Перемістити в «" + status.getTitle() + "»");
            item.setEnabled(task.canChangeStatus(status));
            item.addActionListener(e -> handleDrop(task, status));
            menu.add(item);
        }
        return menu;
    }

    private void installDrag(CardPanel card) {
        DragSource.getDefaultDragSource().createDefaultDragGestureRecognizer(card, DnDConstants.ACTION_MOVE,
                (DragGestureEvent event) -> {
                    Task task = card.getTask();
                    draggedTask = task;
                    StringSelection data = new StringSelection(String.valueOf(task.getId()));
                    DragSourceAdapter end = new DragSourceAdapter() {
                        @Override public void dragDropEnd(DragSourceDropEvent dsde) {
                            draggedTask = null;
                            clearHighlights();
                        }
                    };
                    try {
                        if (DragSource.isDragImageSupported()) {
                            Point origin = event.getDragOrigin();
                            event.startDrag(DragSource.DefaultMoveDrop, card.createDragImage(),
                                    new Point(-origin.x, -origin.y), data, end);
                        } else {
                            event.startDrag(DragSource.DefaultMoveDrop, data, end);
                        }
                    } catch (InvalidDnDOperationException ex) {
                        draggedTask = null;
                    }
                });
    }

    private void clearHighlights() {
        for (ColumnPanel column : columns.values()) {
            column.setHighlight(ColumnPanel.Highlight.NONE);
        }
    }
}
