package com.projectmanager.view;

import com.projectmanager.model.Task;
import com.projectmanager.model.TaskStatus;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GraphicsEnvironment;
import java.awt.datatransfer.DataFlavor;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetAdapter;
import java.awt.dnd.DropTargetDragEvent;
import java.awt.dnd.DropTargetDropEvent;
import java.awt.dnd.DropTargetEvent;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;

<<<<<<< HEAD
/** Колонка Kanban-дошки: заголовок, лічильник і прокручуваний список карток; приймає перетягнуті картки. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
final class ColumnPanel extends JPanel {

    enum Highlight { NONE, ALLOWED, DENIED }

    private final TaskStatus status;
    private final JLabel countLabel = new JLabel("0");
    private final CardListPanel list = new CardListPanel();
    private final JScrollPane scroll = new JScrollPane(list,
            ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    private Integer wipLimit;
    private int cardCount;
    private final Supplier<Task> draggedTask;
    private final BiConsumer<Task, TaskStatus> onDrop;

    ColumnPanel(TaskStatus status, Supplier<Task> draggedTask, BiConsumer<Task, TaskStatus> onDrop) {
        super(new BorderLayout());
        this.status = status;
        this.draggedTask = draggedTask;
        this.onDrop = onDrop;

        setOpaque(true);
        setBackground(Theme.COLUMN_BG);
        setBorder(BorderFactory.createMatteBorder(4, 0, 0, 0, Theme.statusColor(status)));

        JLabel title = new JLabel(status.getTitle());
        title.setFont(Theme.COLUMN_FONT);
        title.setForeground(Theme.TEXT);
        countLabel.setFont(Theme.COLUMN_FONT);
        countLabel.setForeground(Theme.MUTED);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(10, 12, 8, 12));
        header.add(title, BorderLayout.WEST);
        header.add(countLabel, BorderLayout.EAST);

        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        scroll.getViewport().setBackground(Theme.COLUMN_BG);

        add(header, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        if (!GraphicsEnvironment.isHeadless()) {
            new DropTarget(this, DnDConstants.ACTION_MOVE, new ColumnDropListener(), true);
        }
    }

    void setCards(List<CardPanel> cards) {
        list.setCards(cards);
        cardCount = cards.size();
        updateCount();
    }

    /** Ліміт WIP (лише Kanban); null — без ліміту. */
    void setWipLimit(Integer wipLimit) {
        this.wipLimit = wipLimit;
        updateCount();
    }

    private boolean isFull() {
        return wipLimit != null && cardCount >= wipLimit;
    }

    private void updateCount() {
        if (wipLimit == null) {
            countLabel.setText(String.valueOf(cardCount));
            countLabel.setForeground(Theme.MUTED);
        } else {
            countLabel.setText(cardCount + " / " + wipLimit + " WIP");
            countLabel.setForeground(cardCount > wipLimit ? Theme.ERROR
                    : cardCount == wipLimit ? new Color(0xFF8B00) : Theme.MUTED);
        }
    }

    void setHighlight(Highlight highlight) {
        Color color = switch (highlight) {
            case NONE    -> Theme.COLUMN_BG;
            case ALLOWED -> Theme.COLUMN_OK;
            case DENIED  -> Theme.COLUMN_DENY;
        };
        setBackground(color);
        list.setBackground(color);
        scroll.getViewport().setBackground(color);
        repaint();
    }

<<<<<<< HEAD
    /** Слухач перетягування: підсвічує колонку синім, якщо перехід дозволено станом, і червоним, якщо ні. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    private final class ColumnDropListener extends DropTargetAdapter {

        @Override public void dragEnter(DropTargetDragEvent e) { handle(e); }
        @Override public void dragOver(DropTargetDragEvent e)  { handle(e); }
        @Override public void dragExit(DropTargetEvent e)      { setHighlight(Highlight.NONE); }

        private void handle(DropTargetDragEvent e) {
            Task task = draggedTask.get();
            if (task == null) {
                e.rejectDrag();
                return;
            }
            if (task.getStatus() == status) {
                setHighlight(Highlight.NONE);
            } else {
                boolean allowed = task.canChangeStatus(status) && !isFull();
                setHighlight(allowed ? Highlight.ALLOWED : Highlight.DENIED);
            }
            e.acceptDrag(DnDConstants.ACTION_MOVE);
        }

        @Override
        public void drop(DropTargetDropEvent e) {
            Task task = draggedTask.get();
            setHighlight(Highlight.NONE);
            if (task == null || !e.isDataFlavorSupported(DataFlavor.stringFlavor)) {
                e.rejectDrop();
                return;
            }
            e.acceptDrop(DnDConstants.ACTION_MOVE);
            e.dropComplete(true);
            SwingUtilities.invokeLater(() -> onDrop.accept(task, status));
        }
    }
}
