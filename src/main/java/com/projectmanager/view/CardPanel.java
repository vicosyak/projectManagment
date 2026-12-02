package com.projectmanager.view;

import com.projectmanager.model.Task;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.JPanel;

<<<<<<< HEAD
/** Картка завдання на дошці. Малюється вручну, щоб висота точно залежала від ширини колонки. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
final class CardPanel extends JPanel {

    private static final int PAD = 10;
    private static final int STRIPE = 5;
    private static final int ARC = 8;
    private static final int GAP = 4;

    private final Task task;
    private final boolean assignedToMe;
    private boolean hover;
    private boolean selected;

    private int layoutWidth = -1;
    private int layoutHeight;
    private List<String> titleLines = List.of();
    private List<String> descriptionLines = List.of();
    private String footerText = "";

    CardPanel(Task task, boolean assignedToMe) {
        this.task = task;
        this.assignedToMe = assignedToMe;
        setOpaque(false);
        setToolTipText("Подвійний клік — деталі та файли, правий клік — меню");
    }

    Task getTask() {
        return task;
    }

    void setHover(boolean hover) {
        this.hover = hover;
        repaint();
    }

    void setSelected(boolean selected) {
        this.selected = selected;
        repaint();
    }

<<<<<<< HEAD
    /** Висота картки для заданої ширини. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    int heightFor(int width) {
        prepare(width);
        return layoutHeight;
    }

    private void prepare(int width) {
        if (width == layoutWidth) {
            return;
        }
        layoutWidth = width;
        int textWidth = width - STRIPE - 2 * PAD;
        FontMetrics meta = getFontMetrics(Theme.META_FONT);
        FontMetrics title = getFontMetrics(Theme.TITLE_FONT);
        FontMetrics body = getFontMetrics(Theme.BODY_FONT);

        titleLines = TextWrap.wrap(task.getTitle(), title, textWidth, 3);
        descriptionLines = TextWrap.wrap(task.getDescription(), body, textWidth, 2);
        List<String> footer = TextWrap.wrap(buildFooter(), meta, textWidth, 1);
        footerText = footer.isEmpty() ? "" : footer.get(0);

        int h = PAD + meta.getHeight() + GAP + titleLines.size() * title.getHeight();
        if (!descriptionLines.isEmpty()) {
            h += GAP + descriptionLines.size() * body.getHeight();
        }
        h += GAP + meta.getHeight();
        layoutHeight = h + PAD;
    }

<<<<<<< HEAD
    /** Виконавець, ітерація та реліз — одним рядком під карткою. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    private String buildFooter() {
        StringBuilder sb = new StringBuilder();
        if (task.getAssigneeName() != null) {
            sb.append(task.getAssigneeName()).append(assignedToMe ? " (ви)" : "");
        } else {
            sb.append("не призначено");
        }
        if (task.getIterationName() != null) {
            sb.append("  ·  ").append(task.getIterationName());
        }
        if (task.getVersionName() != null) {
            sb.append("  ·  реліз ").append(task.getVersionName());
        }
        if (task.getAttachmentCount() > 0) {
            sb.append("  ·  файлів: ").append(task.getAttachmentCount());
        }
        return sb.toString();
    }

    BufferedImage createDragImage() {
        BufferedImage image = new BufferedImage(Math.max(1, getWidth()), Math.max(1, getHeight()),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        g2.setComposite(AlphaComposite.SrcOver.derive(0.85f));
        paint(g2);
        g2.dispose();
        return image;
    }

    @Override
    protected void paintComponent(Graphics g) {
        prepare(getWidth());
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        Color priorityColor = Theme.priorityColor(task.getPriority());
        Shape shape = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, ARC, ARC);

        g2.setColor(Theme.CARD_BG);
        g2.fill(shape);
        Shape oldClip = g2.getClip();
        g2.clip(shape);
        g2.setColor(priorityColor);
        g2.fillRect(0, 0, STRIPE, h);
        g2.setClip(oldClip);

        g2.setStroke(new BasicStroke(selected ? 2f : 1f));
        g2.setColor(selected ? Theme.ACCENT : hover ? Theme.BORDER_HOVER : Theme.BORDER);
        g2.draw(shape);

        int x = STRIPE + PAD;
        int y = PAD;

        FontMetrics meta = g2.getFontMetrics(Theme.META_FONT);
        int baseline = y + meta.getAscent();
        g2.setFont(Theme.META_FONT);
        g2.setColor(Theme.MUTED);
        g2.drawString("#" + task.getId(), x, baseline);
        String priority = Theme.priorityLabel(task.getPriority());
        g2.setFont(Theme.META_BOLD);
        g2.setColor(priorityColor);
        g2.drawString(priority, w - PAD - g2.getFontMetrics().stringWidth(priority), baseline);
        y += meta.getHeight() + GAP;

        FontMetrics title = g2.getFontMetrics(Theme.TITLE_FONT);
        g2.setFont(Theme.TITLE_FONT);
        g2.setColor(Theme.TEXT);
        for (String line : titleLines) {
            g2.drawString(line, x, y + title.getAscent());
            y += title.getHeight();
        }

        if (!descriptionLines.isEmpty()) {
            y += GAP;
            FontMetrics body = g2.getFontMetrics(Theme.BODY_FONT);
            g2.setFont(Theme.BODY_FONT);
            g2.setColor(Theme.MUTED);
            for (String line : descriptionLines) {
                g2.drawString(line, x, y + body.getAscent());
                y += body.getHeight();
            }
        }

        y += GAP;
        g2.setFont(Theme.META_FONT);
        g2.setColor(task.getAssigneeName() == null ? Theme.BORDER_HOVER : Theme.MUTED);
        g2.drawString(footerText, x, y + meta.getAscent());
        g2.dispose();
    }
}
