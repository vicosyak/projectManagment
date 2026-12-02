package com.projectmanager.model;

import java.time.LocalDateTime;

/** Вкладений файл завдання. */
public class Attachment extends StoredFile {

    public Attachment(int id, int taskId, String fileName, long fileSize,
                      Integer uploadedById, String uploadedByName, LocalDateTime uploadedAt) {
        super(id, taskId, fileName, fileSize, uploadedById, uploadedByName, uploadedAt);
    }

    public int getTaskId() {
        return getOwnerId();
    }
}
