package com.projectmanager.model;

import java.time.LocalDateTime;

<<<<<<< HEAD
/** Виконуваний файл (артефакт збірки) конкретної версії. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
public class Artifact extends StoredFile {

    public Artifact(int id, int versionId, String fileName, long fileSize,
                    Integer uploadedById, String uploadedByName, LocalDateTime uploadedAt) {
        super(id, versionId, fileName, fileSize, uploadedById, uploadedByName, uploadedAt);
    }

    public int getVersionId() {
        return getOwnerId();
    }
}
