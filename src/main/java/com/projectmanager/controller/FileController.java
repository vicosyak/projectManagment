package com.projectmanager.controller;

import com.projectmanager.dao.DataAccessException;
import com.projectmanager.model.Artifact;
import com.projectmanager.model.Attachment;
import com.projectmanager.model.Project;
import com.projectmanager.model.Task;
import com.projectmanager.model.User;
import com.projectmanager.model.Version;
import com.projectmanager.service.BusinessException;
import com.projectmanager.service.FileService;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

<<<<<<< HEAD
/** Вкладення до завдань та артефакти версій. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
public class FileController {

    private final FileService service;
    private final FileView view;
    private final User actor;

    public FileController(FileService service, FileView view, User actor) {
        this.service = service;
        this.view = view;
        this.actor = actor;
    }

    private <T> Optional<T> attempt(Supplier<T> action) {
        try {
            return Optional.ofNullable(action.get());
        } catch (BusinessException | DataAccessException e) {
            view.showError(e.getMessage());
            return Optional.empty();
        }
    }

    // ---- вкладення завдань ----
    public List<Attachment> listAttachments(Project project, Task task) {
        return attempt(() -> service.listAttachments(project, actor, task)).orElse(List.of());
    }

    public Optional<Attachment> addAttachment(Project project, Task task, Path file) {
        Optional<Attachment> added = attempt(() -> service.addAttachment(project, actor, task, file));
        added.ifPresent(a -> view.onFileUploaded("до завдання #" + task.getId(), a));
        return added;
    }

    public boolean downloadAttachment(Project project, Task task, Attachment attachment, Path target) {
        Optional<Boolean> done = attempt(() -> {
            service.downloadAttachment(project, actor, task, attachment, target);
            return Boolean.TRUE;
        });
        done.ifPresent(ok -> view.onFileDownloaded(attachment, target));
        return done.isPresent();
    }

    public boolean deleteAttachment(Project project, Task task, Attachment attachment) {
        Optional<Boolean> done = attempt(() -> {
            service.deleteAttachment(project, actor, task, attachment);
            return Boolean.TRUE;
        });
        done.ifPresent(ok -> view.onFileDeleted("із завдання #" + task.getId(), attachment));
        return done.isPresent();
    }

    // ---- артефакти версій ----
    public List<Artifact> listArtifacts(Project project, Version version) {
        return attempt(() -> service.listArtifacts(project, actor, version)).orElse(List.of());
    }

    public Optional<Artifact> addArtifact(Project project, Version version, Path file) {
        Optional<Artifact> added = attempt(() -> service.addArtifact(project, actor, version, file));
        added.ifPresent(a -> view.onFileUploaded("для версії " + version.getVersionName(), a));
        return added;
    }

    public boolean downloadArtifact(Project project, Version version, Artifact artifact, Path target) {
        Optional<Boolean> done = attempt(() -> {
            service.downloadArtifact(project, actor, version, artifact, target);
            return Boolean.TRUE;
        });
        done.ifPresent(ok -> view.onFileDownloaded(artifact, target));
        return done.isPresent();
    }

    public boolean deleteArtifact(Project project, Version version, Artifact artifact) {
        Optional<Boolean> done = attempt(() -> {
            service.deleteArtifact(project, actor, version, artifact);
            return Boolean.TRUE;
        });
        done.ifPresent(ok -> view.onFileDeleted("з версії " + version.getVersionName(), artifact));
        return done.isPresent();
    }
}
