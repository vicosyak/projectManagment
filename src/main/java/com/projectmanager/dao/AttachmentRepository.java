package com.projectmanager.dao;

import com.projectmanager.model.Attachment;

import java.time.LocalDateTime;

<<<<<<< HEAD
/** Вкладені файли завдань (таблиця attachments). */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
public class AttachmentRepository extends FileRepository<Attachment> {

    public AttachmentRepository() {
        super("attachments", "task_id");
    }

    @Override
    protected Attachment create(int id, int ownerId, String fileName, long fileSize,
                                Integer uploadedById, String uploadedByName, LocalDateTime uploadedAt) {
        return new Attachment(id, ownerId, fileName, fileSize, uploadedById, uploadedByName, uploadedAt);
    }
}
