package com.projectmanager.controller;

import com.projectmanager.dao.DataAccessException;
import com.projectmanager.model.Iteration;
import com.projectmanager.model.Methodology;
import com.projectmanager.model.Project;
import com.projectmanager.model.ProjectMember;
import com.projectmanager.model.RupPhase;
import com.projectmanager.model.User;
import com.projectmanager.model.Version;
import com.projectmanager.service.BusinessException;
import com.projectmanager.service.ProjectService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

<<<<<<< HEAD
/** Керує проєктами, командою, ітераціями та релізами від імені поточного користувача. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
public class ProjectController {

    private final ProjectService service;
    private final ProjectView view;
    private final User actor;

    public ProjectController(ProjectService service, ProjectView view, User actor) {
        this.service = service;
        this.view = view;
        this.actor = actor;
    }

<<<<<<< HEAD
    /** Виконує дію; бізнес-помилки та помилки БД показуються через view, а результат — порожній. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    private <T> Optional<T> attempt(Supplier<T> action) {
        try {
            return Optional.ofNullable(action.get());
        } catch (BusinessException | IllegalArgumentException | DataAccessException e) {
            view.showError(e.getMessage());
            return Optional.empty();
        }
    }

    public Optional<Project> createProject(String name, String description, Methodology methodology) {
        Optional<Project> created = attempt(() -> service.createProject(name, description, methodology, actor));
        created.ifPresent(view::onProjectCreated);
        return created;
    }

    public List<Project> listProjects() {
        Optional<List<Project>> projects = attempt(() -> service.listProjects(actor));
        projects.ifPresent(view::renderProjects);
        return projects.orElse(List.of());
    }

    public List<ProjectMember> listMembers(Project project) {
        return attempt(() -> service.listMembers(project, actor)).orElse(List.of());
    }

    public boolean addMember(Project project, String email) {
        Optional<User> added = attempt(() -> service.addMemberByEmail(project, actor, email));
        added.ifPresent(user -> view.onMemberAdded(project, user));
        return added.isPresent();
    }

    public boolean removeMember(Project project, User member) {
        Optional<Boolean> removed = attempt(() -> {
            service.removeMember(project, actor, member);
            return Boolean.TRUE;
        });
        removed.ifPresent(ok -> view.onMemberRemoved(project, member));
        return removed.isPresent();
    }

    public List<Iteration> listIterations(Project project) {
        return attempt(() -> service.listIterations(project, actor)).orElse(List.of());
    }

    public Optional<Iteration> createIteration(Project project, String name, RupPhase phase,
                                               LocalDate start, LocalDate end) {
        Optional<Iteration> created = attempt(() -> service.createIteration(project, actor, name, phase, start, end));
        created.ifPresent(iteration -> view.onIterationCreated(project, iteration));
        return created;
    }

    public List<Version> listVersions(Project project) {
        return attempt(() -> service.listVersions(project, actor)).orElse(List.of());
    }

    public Optional<Version> createVersion(Project project, String versionName) {
        Optional<Version> created = attempt(() -> service.createVersion(project, actor, versionName));
        created.ifPresent(version -> view.onVersionCreated(project, version));
        return created;
    }
}
