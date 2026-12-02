package com.projectmanager.service;

import com.projectmanager.dao.ArtifactRepository;
import com.projectmanager.dao.AttachmentRepository;
import com.projectmanager.dao.DataAccessException;
import com.projectmanager.dao.FileRepository;
import com.projectmanager.dao.ProjectRepository;
import com.projectmanager.dao.VersionRepository;
import com.projectmanager.model.Artifact;
import com.projectmanager.model.Attachment;
import com.projectmanager.model.Project;
import com.projectmanager.model.Role;
import com.projectmanager.model.StoredFile;
import com.projectmanager.model.Task;
import com.projectmanager.model.User;
import com.projectmanager.model.Version;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

<<<<<<< HEAD
/** Вкладення завдань і артефакти версій: доступ лише для учасників проєкту. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
public class FileService {

    public static final long MAX_FILE_SIZE = 20L * 1024 * 1024;
    private static final int MAX_NAME_LENGTH = 255;

    private final AttachmentRepository attachments;
    private final ArtifactRepository artifacts;
<<<<<<< HEAD
    private final VersionRepository versions;
    private final AccessChecker access;
=======
    private final ProjectRepository projects;
    private final VersionRepository versions;
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96

    public FileService(AttachmentRepository attachments, ArtifactRepository artifacts,
                       ProjectRepository projects, VersionRepository versions) {
        this.attachments = attachments;
        this.artifacts = artifacts;
<<<<<<< HEAD
        this.versions = versions;
        this.access = new AccessChecker(projects);
    }

    // ------------------------------------------------------------ вкладення завдань

    public List<Attachment> listAttachments(Project project, User actor, Task task) {
        access.requireMember(project, actor);
=======
        this.projects = projects;
        this.versions = versions;
    }


    public List<Attachment> listAttachments(Project project, User actor, Task task) {
        requireMember(project, actor);
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
        requireTaskInProject(project, task);
        return attachments.findByOwner(task.getId());
    }

    public Attachment addAttachment(Project project, User actor, Task task, Path file) {
<<<<<<< HEAD
        access.requireMember(project, actor);
=======
        requireMember(project, actor);
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
        requireTaskInProject(project, task);
        return store(attachments, task.getId(), file, actor);
    }

    public void downloadAttachment(Project project, User actor, Task task, Attachment attachment, Path target) {
<<<<<<< HEAD
        access.requireMember(project, actor);
=======
        requireMember(project, actor);
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
        requireTaskInProject(project, task);
        export(attachments, attachment, task.getId(), target);
    }

    public void deleteAttachment(Project project, User actor, Task task, Attachment attachment) {
<<<<<<< HEAD
        Role role = access.requireMember(project, actor);
=======
        Role role = requireMember(project, actor);
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
        requireTaskInProject(project, task);
        remove(attachments, attachment, task.getId(), role, actor);
    }

<<<<<<< HEAD
    // ------------------------------------------------------------ артефакти версій (Agile / RUP)

    public List<Artifact> listArtifacts(Project project, User actor, Version version) {
        access.requireMember(project, actor);
=======

    public List<Artifact> listArtifacts(Project project, User actor, Version version) {
        requireMember(project, actor);
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
        requireVersionInProject(project, version);
        return artifacts.findByOwner(version.getId());
    }

    public Artifact addArtifact(Project project, User actor, Version version, Path file) {
<<<<<<< HEAD
        access.requireMember(project, actor);
=======
        requireMember(project, actor);
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
        requireVersionInProject(project, version);
        return store(artifacts, version.getId(), file, actor);
    }

    public void downloadArtifact(Project project, User actor, Version version, Artifact artifact, Path target) {
<<<<<<< HEAD
        access.requireMember(project, actor);
=======
        requireMember(project, actor);
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
        requireVersionInProject(project, version);
        export(artifacts, artifact, version.getId(), target);
    }

    public void deleteArtifact(Project project, User actor, Version version, Artifact artifact) {
<<<<<<< HEAD
        Role role = access.requireMember(project, actor);
=======
        Role role = requireMember(project, actor);
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
        requireVersionInProject(project, version);
        remove(artifacts, artifact, version.getId(), role, actor);
    }

<<<<<<< HEAD
    // ------------------------------------------------------------ спільна логіка
=======

    private Role requireMember(Project project, User actor) {
        return projects.getMemberRole(project.getId(), actor.getId())
                .orElseThrow(() -> new BusinessException("Ви не є учасником цього проєкту"));
    }
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96

    private void requireTaskInProject(Project project, Task task) {
        if (task.getId() == null || task.getProjectId() != project.getId()) {
            throw new BusinessException("Завдання належить іншому проєкту");
        }
    }

    private void requireVersionInProject(Project project, Version version) {
        if (!project.getMethodology().usesReleases()) {
            throw new BusinessException("Методологія " + project.getMethodology().getTitle()
                    + " не використовує релізи та артефакти");
        }
        boolean belongs = versions.findByProject(project.getId()).stream()
                .anyMatch(v -> v.getId().equals(version.getId()));
        if (!belongs) {
            throw new BusinessException("Версія не належить цьому проєкту");
        }
    }

    private <T extends StoredFile> T store(FileRepository<T> repository, int ownerId, Path file, User actor) {
        if (file == null || !Files.isRegularFile(file)) {
            throw new BusinessException("Файл не знайдено");
        }
        String name = file.getFileName().toString();
        if (name.length() > MAX_NAME_LENGTH) {
            throw new BusinessException("Назва файлу задовга (максимум " + MAX_NAME_LENGTH + " символів)");
        }
        try {
            long size = Files.size(file);
            if (size == 0) {
                throw new BusinessException("Файл порожній");
            }
            if (size > MAX_FILE_SIZE) {
                throw new BusinessException("Файл завеликий: максимальний розмір — "
                        + MAX_FILE_SIZE / (1024 * 1024) + " МБ");
            }
            try (InputStream in = Files.newInputStream(file)) {
                return repository.save(ownerId, name, size, in, actor.getId());
            }
        } catch (IOException e) {
            throw new BusinessException("Не вдалося прочитати файл: " + e.getMessage());
        }
    }

    private <T extends StoredFile> T findOwned(FileRepository<T> repository, StoredFile file, int ownerId) {
        return repository.findById(file.getId())
                .filter(stored -> stored.getOwnerId() == ownerId)
                .orElseThrow(() -> new BusinessException("Файл більше не існує"));
    }

<<<<<<< HEAD
    private <T extends StoredFile> void export(FileRepository<T> repository, StoredFile file,
                                               int ownerId, Path target) {
=======
    private <T extends StoredFile> void export(FileRepository<T> repository, StoredFile file, int ownerId, Path target) {
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
        T stored = findOwned(repository, file, ownerId);
        try (OutputStream out = Files.newOutputStream(target)) {
            repository.copyContent(stored.getId(), out);
        } catch (IOException e) {
            throw new BusinessException("Не вдалося записати файл: " + e.getMessage());
        } catch (DataAccessException e) {
<<<<<<< HEAD
            try { Files.deleteIfExists(target); } catch (IOException ignored) { }
=======
            try {
                Files.deleteIfExists(target);
            } catch (IOException ignored) {
                // неповний файл залишився — користувач побачить помилку нижче
            }
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
            throw e;
        }
    }

<<<<<<< HEAD
    private <T extends StoredFile> void remove(FileRepository<T> repository, StoredFile file,
                                               int ownerId, Role role, User actor) {
        T stored = findOwned(repository, file, ownerId);
        if (role != Role.MANAGER && !actor.getId().equals(stored.getUploadedById())) {
            throw new BusinessException(
                    "Видалити файл може лише той, хто його завантажив, або менеджер проєкту");
=======
    private <T extends StoredFile> void remove(FileRepository<T> repository, StoredFile file, int ownerId,
                                               Role role, User actor) {
        T stored = findOwned(repository, file, ownerId);
        if (role != Role.MANAGER && !actor.getId().equals(stored.getUploadedById())) {
            throw new BusinessException("Видалити файл може лише той, хто його завантажив, або менеджер проєкту");
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
        }
        repository.delete(stored.getId());
    }
}
