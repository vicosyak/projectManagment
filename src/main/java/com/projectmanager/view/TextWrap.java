package com.projectmanager.view;

import java.awt.FontMetrics;
import java.util.ArrayList;
import java.util.List;

<<<<<<< HEAD
/** Перенесення тексту за словами за реальною шириною шрифту. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
final class TextWrap {

    private TextWrap() { }

    static List<String> wrap(String text, FontMetrics fm, int maxWidth, int maxLines) {
        List<String> lines = new ArrayList<>();
        if (text == null || text.isBlank() || maxWidth <= 0) {
            return lines;
        }
        StringBuilder line = new StringBuilder();
        for (String raw : text.trim().split("\\s+")) {
            for (String word : breakWord(raw, fm, maxWidth)) {
                String candidate = line.length() == 0 ? word : line + " " + word;
                if (line.length() > 0 && fm.stringWidth(candidate) > maxWidth) {
                    lines.add(line.toString());
                    line = new StringBuilder(word);
                } else {
                    line = new StringBuilder(candidate);
                }
            }
        }
        if (line.length() > 0) {
            lines.add(line.toString());
        }
        if (lines.size() > maxLines) {
            lines = new ArrayList<>(lines.subList(0, maxLines));
            lines.set(maxLines - 1, ellipsize(lines.get(maxLines - 1), fm, maxWidth));
        }
        return lines;
    }

    private static List<String> breakWord(String word, FontMetrics fm, int maxWidth) {
        List<String> parts = new ArrayList<>();
        if (fm.stringWidth(word) <= maxWidth) {
            parts.add(word);
            return parts;
        }
        StringBuilder piece = new StringBuilder();
        for (char ch : word.toCharArray()) {
            if (piece.length() > 0 && fm.stringWidth(piece.toString() + ch) > maxWidth) {
                parts.add(piece.toString());
                piece = new StringBuilder();
            }
            piece.append(ch);
        }
        if (piece.length() > 0) {
            parts.add(piece.toString());
        }
        return parts;
    }

    private static String ellipsize(String line, FontMetrics fm, int maxWidth) {
        String result = line + "…";
        while (result.length() > 1 && fm.stringWidth(result) > maxWidth) {
            result = result.substring(0, result.length() - 2) + "…";
        }
        return result;
    }
}
