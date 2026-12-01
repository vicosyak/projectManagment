package com.projectmanager.dao;

import com.projectmanager.model.Attachment;

import java.time.LocalDateTime;

/** Вкладені файли завдань (таблиця attachments). */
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
