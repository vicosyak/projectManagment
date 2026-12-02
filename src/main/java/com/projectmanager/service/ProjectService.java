package com.projectmanager.service;

import com.projectmanager.dao.IterationRepository;
import com.projectmanager.dao.ProjectRepository;
import com.projectmanager.dao.UserRepository;
import com.projectmanager.dao.VersionRepository;
import com.projectmanager.model.Iteration;
import com.projectmanager.model.Methodology;
import com.projectmanager.model.Project;
import com.projectmanager.model.ProjectMember;
<<<<<<< HEAD
import com.projectmanager.model.Role;
import com.projectmanager.model.RupPhase;
=======
import com.projectmanager.model.RupPhase;
import com.projectmanager.model.Role;
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
import com.projectmanager.model.User;
import com.projectmanager.model.Version;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

<<<<<<< HEAD
/** Проєкти, команда, ітерації та релізи з перевіркою прав і правил методології. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
public class ProjectService {

    private final ProjectRepository projects;
    private final UserRepository users;
    private final IterationRepository iterations;
    private final VersionRepository versions;
<<<<<<< HEAD
    private final AccessChecker access;
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96

    public ProjectService(ProjectRepository projects, UserRepository users,
                          IterationRepository iterations, VersionRepository versions) {
        this.projects = projects;
        this.users = users;
        this.iterations = iterations;
        this.versions = versions;
<<<<<<< HEAD
        this.access = new AccessChecker(projects);
    }

    // ------------------------------------------------------------ перевірка прав (делегування до AccessChecker)

    public Role requireMember(Project project, User actor) {
        return access.requireMember(project, actor);
    }

    public void requireManager(Project project, User actor, String action) {
        access.requireManager(project, actor, action);
=======
    }

    // ------------------------------------------------------------ перевірка прав

    public Role requireMember(Project project, User actor) {
        return projects.getMemberRole(project.getId(), actor.getId())
                .orElseThrow(() -> new BusinessException("Ви не є учасником цього проєкту"));
    }

    public void requireManager(Project project, User actor, String action) {
        if (requireMember(project, actor) != Role.MANAGER) {
            throw new BusinessException("Лише менеджер проєкту може " + action);
        }
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    }

    // ------------------------------------------------------------ проєкти й команда

<<<<<<< HEAD
    /** Автор проєкту автоматично стає його менеджером. */
=======
    /** Автор проєкту автоматично стає його менеджером (адміністратором). */
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    public Project createProject(String name, String description, Methodology methodology, User creator) {
        Project project = new Project(name, description, methodology, creator.getId());
        project.setManagerName(creator.getFullName());
        return projects.save(project);
    }

<<<<<<< HEAD
    /** Лише проєкти, де користувач є менеджером або доданим учасником. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    public List<Project> listProjects(User user) {
        return projects.findAllForUser(user.getId());
    }

    public List<ProjectMember> listMembers(Project project, User actor) {
<<<<<<< HEAD
        access.requireMember(project, actor);
        return projects.findMembers(project.getId());
    }

    /** Менеджер додає до команди вже зареєстрованого користувача за його поштою. */
    public User addMemberByEmail(Project project, User actor, String email) {
        access.requireManager(project, actor, "додавати учасників");
=======
        requireMember(project, actor);
        return projects.findMembers(project.getId());
    }

    public User addMemberByEmail(Project project, User actor, String email) {
        requireManager(project, actor, "додавати учасників");
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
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
<<<<<<< HEAD
        access.requireManager(project, actor, "видаляти учасників");
=======
        requireManager(project, actor, "видаляти учасників");
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
        if (member.getId() == project.getManagerId()) {
            throw new BusinessException("Менеджера проєкту видалити не можна");
        }
        if (!projects.removeMember(project.getId(), member.getId())) {
            throw new BusinessException("Користувач не є учасником проєкту");
        }
    }

    // ------------------------------------------------------------ ітерації (Agile / RUP)

    public List<Iteration> listIterations(Project project, User actor) {
<<<<<<< HEAD
        access.requireMember(project, actor);
        return project.getMethodology().usesIterations()
                ? iterations.findByProject(project.getId())
                : List.of();
=======
        requireMember(project, actor);
        return project.getMethodology().usesIterations() ? iterations.findByProject(project.getId()) : List.of();
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    }

    public Iteration createIteration(Project project, User actor, String name, RupPhase phase,
                                     LocalDate start, LocalDate end) {
<<<<<<< HEAD
        access.requireManager(project, actor, "створювати спринти та ітерації");
=======
        requireManager(project, actor, "створювати спринти та ітерації");
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
        Methodology methodology = project.getMethodology();
        if (!methodology.usesIterations()) {
            throw new BusinessException("Методологія Kanban не використовує спринти та ітерації");
        }
        if (methodology.usesPhases() && phase == null) {
            throw new BusinessException("Оберіть фазу RUP для ітерації");
        }
<<<<<<< HEAD
        Iteration created = new Iteration(null, project.getId(), name,
                methodology.usesPhases() ? phase : null, start, end);
=======
        Iteration created = new Iteration(null, project.getId(), name, methodology.usesPhases() ? phase : null, start, end);
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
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
<<<<<<< HEAD
        access.requireMember(project, actor);
        return project.getMethodology().usesReleases()
                ? versions.findByProject(project.getId())
                : List.of();
    }

    public Version createVersion(Project project, User actor, String versionName) {
        access.requireManager(project, actor, "створювати релізи");
=======
        requireMember(project, actor);
        return project.getMethodology().usesReleases() ? versions.findByProject(project.getId()) : List.of();
    }

    public Version createVersion(Project project, User actor, String versionName) {
        requireManager(project, actor, "створювати релізи");
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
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
