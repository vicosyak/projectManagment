package com.projectmanager.dao;

import com.projectmanager.model.Artifact;

import java.time.LocalDateTime;

<<<<<<< HEAD
/** Виконувані файли версій (таблиця version_artifacts). */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
public class ArtifactRepository extends FileRepository<Artifact> {

    public ArtifactRepository() {
        super("version_artifacts", "version_id");
    }

    @Override
    protected Artifact create(int id, int ownerId, String fileName, long fileSize,
                              Integer uploadedById, String uploadedByName, LocalDateTime uploadedAt) {
        return new Artifact(id, ownerId, fileName, fileSize, uploadedById, uploadedByName, uploadedAt);
    }
}
