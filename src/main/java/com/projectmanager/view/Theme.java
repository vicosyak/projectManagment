package com.projectmanager.view;

import com.projectmanager.model.TaskPriority;
import com.projectmanager.model.TaskStatus;

import java.awt.Color;
import java.awt.Font;

<<<<<<< HEAD
/** Кольори, шрифти й підписи, спільні для всіх вікон. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
final class Theme {

    static final Color BOARD_BG    = new Color(0xF4F5F7);
    static final Color COLUMN_BG   = new Color(0xEBECF0);
    static final Color COLUMN_OK   = new Color(0xDEEBFF);
    static final Color COLUMN_DENY = new Color(0xFFEBE6);
    static final Color CARD_BG     = Color.WHITE;
    static final Color BORDER      = new Color(0xDFE1E6);
    static final Color BORDER_HOVER = new Color(0xA5ADBA);
    static final Color ACCENT      = new Color(0x0052CC);
    static final Color TEXT        = new Color(0x172B4D);
    static final Color MUTED       = new Color(0x6B778C);
    static final Color ERROR       = new Color(0xDE350B);

    static final Font TITLE_FONT    = new Font("SansSerif", Font.BOLD, 13);
    static final Font BODY_FONT     = new Font("SansSerif", Font.PLAIN, 12);
    static final Font META_FONT     = new Font("SansSerif", Font.PLAIN, 11);
    static final Font META_BOLD     = new Font("SansSerif", Font.BOLD, 11);
    static final Font COLUMN_FONT   = new Font("SansSerif", Font.BOLD, 14);
    static final Font HEADLINE_FONT = new Font("SansSerif", Font.BOLD, 22);

    private Theme() { }

    static Color priorityColor(TaskPriority priority) {
        return switch (priority) {
            case HIGH   -> new Color(0xDE350B);
            case MEDIUM -> new Color(0xFF991F);
            case LOW    -> new Color(0x36B37E);
        };
    }

    static String priorityLabel(TaskPriority priority) {
        return switch (priority) {
            case HIGH   -> "Високий";
            case MEDIUM -> "Середній";
            case LOW    -> "Низький";
        };
    }

    static Color statusColor(TaskStatus status) {
        return switch (status) {
            case TODO        -> new Color(0x6B778C);
            case IN_PROGRESS -> new Color(0x0052CC);
            case DONE        -> new Color(0x36B37E);
        };
    }

<<<<<<< HEAD
    /** Екранує текст для вставки в HTML-мітки Swing. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    static String html(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
