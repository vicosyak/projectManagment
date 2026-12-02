package com.projectmanager.view;

import java.awt.Component;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

<<<<<<< HEAD
/** Вибір файлів на диску для завантаження в систему та збереження з системи. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
final class FileDialogs {

    private FileDialogs() { }

<<<<<<< HEAD
    /** Вибір файлу для завантаження. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    static Optional<Path> chooseFileToUpload(Component parent, String title) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(title);
        if (chooser.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return Optional.empty();
        }
        return Optional.of(chooser.getSelectedFile().toPath());
    }

<<<<<<< HEAD
    /** Вибір місця збереження; якщо файл існує, просить підтвердити перезапис. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    static Optional<Path> chooseTargetToSave(Component parent, String suggestedName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Зберегти файл");
        chooser.setSelectedFile(new File(chooser.getCurrentDirectory(), suggestedName));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return Optional.empty();
        }
        Path target = chooser.getSelectedFile().toPath();
        if (Files.exists(target)) {
            int answer = JOptionPane.showConfirmDialog(parent, "Файл «" + target.getFileName() + "» уже існує. Замінити?",
                    "Підтвердження", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) {
                return Optional.empty();
            }
        }
        return Optional.of(target);
    }
}
