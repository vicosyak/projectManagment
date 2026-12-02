package com.projectmanager.dao;

import com.projectmanager.model.Artifact;

import java.time.LocalDateTime;

/** Виконувані файли версій (таблиця version_artifacts). */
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
