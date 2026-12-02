package com.projectmanager.service;

import com.projectmanager.dao.IterationRepository;
import com.projectmanager.dao.ProjectRepository;
import com.projectmanager.dao.UserRepository;
import com.projectmanager.dao.VersionRepository;
import com.projectmanager.model.Iteration;
import com.projectmanager.model.Methodology;
import com.projectmanager.model.Project;
import com.projectmanager.model.ProjectMember;
import com.projectmanager.model.Role;
import com.projectmanager.model.RupPhase;
import com.projectmanager.model.User;
import com.projectmanager.model.Version;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/** Проєкти, команда, ітерації та релізи з перевіркою прав і правил методології. */
public class ProjectService {

    private final ProjectRepository projects;
    private final UserRepository users;
    private final IterationRepository iterations;
    private final VersionRepository versions;
    private final AccessChecker access;

    public ProjectService(ProjectRepository projects, UserRepository users,
                          IterationRepository iterations, VersionRepository versions) {
        this.projects = projects;
        this.users = users;
        this.iterations = iterations;
        this.versions = versions;
        this.access = new AccessChecker(projects);
    }

    // ------------------------------------------------------------ перевірка прав (делегування до AccessChecker)

    public Role requireMember(Project project, User actor) {
        return access.requireMember(project, actor);
    }

    public void requireManager(Project project, User actor, String action) {
        access.requireManager(project, actor, action);
    }

    // ------------------------------------------------------------ проєкти й команда

    /** Автор проєкту автоматично стає його менеджером. */
    public Project createProject(String name, String description, Methodology methodology, User creator) {
        Project project = new Project(name, description, methodology, creator.getId());
        project.setManagerName(creator.getFullName());
        return projects.save(project);
    }

    /** Лише проєкти, де користувач є менеджером або доданим учасником. */
    public List<Project> listProjects(User user) {
        return projects.findAllForUser(user.getId());
    }

    public List<ProjectMember> listMembers(Project project, User actor) {
        access.requireMember(project, actor);
        return projects.findMembers(project.getId());
    }

    /** Менеджер додає до команди вже зареєстрованого користувача за його поштою. */
    public User addMemberByEmail(Project project, User actor, String email) {
        access.requireManager(project, actor, "додавати учасників");
        String normalized = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (normalized.isEmpty()) {
            throw new BusinessException("Введіть пошту користувача");
        }
        if (!User.isCorporateEmail(normalized)) {
            throw new BusinessException("Пошта має бути корпоративною (@" + User.CORPORATE_DOMAIN + ")");
        }
        User user = users.findByEmail(normalized).orElseThrow(() -> new BusinessException(
                "Користувача " + normalized + " ще немає в системі. Він має спершу один раз увійти в застосунок."));
        if (projects.getMemberRole(project.getId(), user.getId()).isPresent()) {
            throw new BusinessException("Користувач уже є учасником проєкту");
        }
        projects.addMember(project.getId(), user.getId(), Role.MEMBER);
        return user;
    }

    public void removeMember(Project project, User actor, User member) {
        access.requireManager(project, actor, "видаляти учасників");
        if (member.getId() == project.getManagerId()) {
            throw new BusinessException("Менеджера проєкту видалити не можна");
        }
        if (!projects.removeMember(project.getId(), member.getId())) {
            throw new BusinessException("Користувач не є учасником проєкту");
        }
    }

    // ------------------------------------------------------------ ітерації (Agile / RUP)

    public List<Iteration> listIterations(Project project, User actor) {
        access.requireMember(project, actor);
        return project.getMethodology().usesIterations()
                ? iterations.findByProject(project.getId())
                : List.of();
    }

    public Iteration createIteration(Project project, User actor, String name, RupPhase phase,
                                     LocalDate start, LocalDate end) {
        access.requireManager(project, actor, "створювати спринти та ітерації");
        Methodology methodology = project.getMethodology();
        if (!methodology.usesIterations()) {
            throw new BusinessException("Методологія Kanban не використовує спринти та ітерації");
        }
        if (methodology.usesPhases() && phase == null) {
            throw new BusinessException("Оберіть фазу RUP для ітерації");
        }
        Iteration created = new Iteration(null, project.getId(), name,
                methodology.usesPhases() ? phase : null, start, end);
        if (methodology.strictTimeboxes()) {
            for (Iteration existing : iterations.findByProject(project.getId())) {
                if (created.overlaps(existing)) {
                    throw new BusinessException("Спринти не можуть перетинатися за датами: перетин зі «"
                            + existing.getName() + "»");
                }
            }
        }
        return iterations.save(created);
    }

    // ------------------------------------------------------------ релізи (Agile / RUP)

    public List<Version> listVersions(Project project, User actor) {
        access.requireMember(project, actor);
        return project.getMethodology().usesReleases()
                ? versions.findByProject(project.getId())
                : List.of();
    }

    public Version createVersion(Project project, User actor, String versionName) {
        access.requireManager(project, actor, "створювати релізи");
        if (!project.getMethodology().usesReleases()) {
            throw new BusinessException("Методологія Kanban не використовує релізи");
        }
        if (versionName == null || versionName.isBlank()) {
            throw new BusinessException("Вкажіть номер версії");
        }
        String trimmed = versionName.trim();
        if (trimmed.length() > 50) {
            throw new BusinessException("Номер версії має містити не більше 50 символів");
        }
        for (Version existing : versions.findByProject(project.getId())) {
            if (existing.getVersionName().equalsIgnoreCase(trimmed)) {
                throw new BusinessException("Версія «" + trimmed + "» уже існує");
            }
        }
        return versions.save(new Version(null, project.getId(), trimmed));
    }
}
