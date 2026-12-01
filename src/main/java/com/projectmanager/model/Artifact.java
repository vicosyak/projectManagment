package com.projectmanager.model;

import java.time.LocalDateTime;

/** Виконуваний файл (артефакт збірки) конкретної версії. */
public class Artifact extends StoredFile {

    public Artifact(int id, int versionId, String fileName, long fileSize,
                    Integer uploadedById, String uploadedByName, LocalDateTime uploadedAt) {
        super(id, versionId, fileName, fileSize, uploadedById, uploadedByName, uploadedAt);
    }

    public int getVersionId() {
        return getOwnerId();
    }
}
