package com.projectmanager.model;

import java.time.LocalDateTime;

<<<<<<< HEAD
/** Вкладений файл завдання. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
public class Attachment extends StoredFile {

    public Attachment(int id, int taskId, String fileName, long fileSize,
                      Integer uploadedById, String uploadedByName, LocalDateTime uploadedAt) {
        super(id, taskId, fileName, fileSize, uploadedById, uploadedByName, uploadedAt);
    }

    public int getTaskId() {
        return getOwnerId();
    }
}
