package com.projectmanager.view;

import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;

<<<<<<< HEAD
/** Вертикальний список карток однієї колонки; розкладка рахується за шириною області перегляду. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
final class CardListPanel extends JPanel implements Scrollable {

    private static final int PAD = 8;
    private static final int GAP = 8;
    private static final int DEFAULT_WIDTH = 260;

    private final List<CardPanel> cards = new ArrayList<>();

    CardListPanel() {
        setLayout(null);
        setOpaque(true);
        setBackground(Theme.COLUMN_BG);
    }

    void setCards(List<CardPanel> newCards) {
        removeAll();
        cards.clear();
        cards.addAll(newCards);
        for (CardPanel card : newCards) {
            add(card);
        }
        revalidate();
        repaint();
    }

    private int availableWidth() {
        if (getParent() instanceof JViewport && getParent().getWidth() > 0) {
            return getParent().getWidth();
        }
        return getWidth() > 0 ? getWidth() : DEFAULT_WIDTH;
    }

    @Override
    public Dimension getPreferredSize() {
        int width = availableWidth();
        int cardWidth = width - 2 * PAD;
        int height = PAD;
        for (CardPanel card : cards) {
            height += card.heightFor(cardWidth) + GAP;
        }
        height += cards.isEmpty() ? PAD : PAD - GAP;
        return new Dimension(width, Math.max(height, 40));
    }

    @Override
    public void doLayout() {
        int cardWidth = getWidth() - 2 * PAD;
        int y = PAD;
        for (CardPanel card : cards) {
            int h = card.heightFor(cardWidth);
            card.setBounds(PAD, y, cardWidth, h);
            y += h + GAP;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (cards.isEmpty()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(Theme.BODY_FONT);
            g2.setColor(Theme.MUTED);
            String text = "Немає завдань";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, (getWidth() - fm.stringWidth(text)) / 2, PAD + fm.getAscent() + 8);
            g2.dispose();
        }
    }

<<<<<<< HEAD
    // ---- Scrollable ----
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    @Override public Dimension getPreferredScrollableViewportSize() { return new Dimension(DEFAULT_WIDTH, 300); }
    @Override public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) { return 24; }
    @Override public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
        return orientation == SwingConstants.VERTICAL ? Math.max(visible.height - 24, 24) : visible.width;
    }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() {
        return getParent() instanceof JViewport && getParent().getHeight() > getPreferredSize().height;
    }
}
