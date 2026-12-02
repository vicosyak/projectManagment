package com.projectmanager.service;

import com.projectmanager.dao.IterationRepository;
import com.projectmanager.dao.ProjectRepository;
import com.projectmanager.dao.TaskRepository;
import com.projectmanager.dao.VersionRepository;
import com.projectmanager.model.CompositeNode;
import com.projectmanager.model.Iteration;
import com.projectmanager.model.Methodology;
import com.projectmanager.model.Project;
import com.projectmanager.model.Task;
import com.projectmanager.model.TaskFilter;
import com.projectmanager.model.TaskLeaf;
import com.projectmanager.model.TaskStatus;
import com.projectmanager.model.User;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Операції із завданнями: доступ лише для учасників, правила методології, State та Observer. */
public class TaskService {

    private final TaskRepository tasks;
    private final ProjectRepository projects;
    private final IterationRepository iterations;
    private final VersionRepository versions;
    private final AccessChecker access;

    public TaskService(TaskRepository tasks, ProjectRepository projects,
                       IterationRepository iterations, VersionRepository versions) {
        this.tasks = tasks;
        this.projects = projects;
        this.iterations = iterations;
        this.versions = versions;
        this.access = new AccessChecker(projects);
    }

    public List<Task> loadTasks(Project project, User actor, TaskFilter filter) {
        access.requireMember(project, actor);
        return tasks.getTasksByProject(project.getId()).stream()
                .filter(filter::matches)
                .collect(Collectors.toList());
    }

    /**
     * Будує дерево Composite: проєкт → ітерації (спринти) → завдання, а також беклог.
     * У Kanban ітерацій немає, тому завдання лежать безпосередньо під проєктом.
     */
    public CompositeNode buildStructure(Project project, User actor) {
        access.requireMember(project, actor);
        Methodology methodology = project.getMethodology();
        List<Task> all = tasks.getTasksByProject(project.getId());
        CompositeNode root = new CompositeNode(CompositeNode.Type.PROJECT,
                project.getName() + " (" + methodology.getTitle() + ")");

        if (!methodology.usesIterations()) {
            all.forEach(task -> root.add(new TaskLeaf(task)));
            return root;
        }
        Map<Integer, CompositeNode> byIteration = new LinkedHashMap<>();
        for (Iteration iteration : iterations.findByProject(project.getId())) {
            CompositeNode node = new CompositeNode(CompositeNode.Type.ITERATION, iteration.getDisplayName());
            byIteration.put(iteration.getId(), node);
            root.add(node);
        }
        CompositeNode backlog = new CompositeNode(CompositeNode.Type.BACKLOG, "Беклог (без прив'язки)");
        for (Task task : all) {
            CompositeNode parent = task.getIterationId() == null
                    ? backlog : byIteration.getOrDefault(task.getIterationId(), backlog);
            parent.add(new TaskLeaf(task));
        }
        root.add(backlog);
        return root;
    }

    public Task createTask(Project project, User actor, Task task) {
        access.requireMember(project, actor);
        if (task.getProjectId() != project.getId()) {
            throw new BusinessException("Завдання належить іншому проєкту");
        }
        validatePlanning(project, task);
        return tasks.saveTask(task);
    }

    /** Будь-який учасник може змінити поля та призначити виконавцем іншого учасника проєкту. */
    public void updateTask(Project project, User actor, Task task) {
        access.requireMember(project, actor);
        validatePlanning(project, task);
        tasks.updateTask(task);
    }

    /**
     * Переміщення картки: правила State → ліміт WIP (Kanban) → запис у БД →
     * зміна моделі й сповіщення Observer-ів.
     */
    public void changeStatus(Project project, User actor, Task task, TaskStatus target) {
        access.requireMember(project, actor);
        if (!task.canChangeStatus(target)) {
            throw new BusinessException("Перехід «" + task.getStatus().getTitle() + "» → «"
                    + target.getTitle() + "» заборонено правилами робочого процесу");
        }
        Integer limit = project.getMethodology().getWipLimit(target);
        if (limit != null && tasks.countByStatus(project.getId(), target) >= limit) {
            throw new BusinessException("Ліміт WIP для колонки «" + target.getTitle() + "» (" + limit
                    + ") досягнуто. Спершу завершіть поточні завдання.");
        }
        tasks.updateTaskStatus(task.getId(), target);
        task.changeStatus(target);   // State + сповіщення Observer-ів
    }

    private void validatePlanning(Project project, Task task) {
        Methodology methodology = project.getMethodology();
        int projectId = project.getId();

        if (task.getAssigneeId() != null
                && projects.getMemberRole(projectId, task.getAssigneeId()).isEmpty()) {
            throw new BusinessException("Виконавцем можна призначити лише учасника цього проєкту");
        }
        if (task.getIterationId() != null) {
            if (!methodology.usesIterations()) {
                throw new BusinessException("У проєкті Kanban завдання не прив'язуються до спринтів чи ітерацій");
            }
            boolean belongs = iterations.findByProject(projectId).stream()
                    .anyMatch(i -> task.getIterationId().equals(i.getId()));
            if (!belongs) {
                throw new BusinessException("Обрана ітерація не належить цьому проєкту");
            }
        }
        if (task.getVersionId() != null) {
            if (!methodology.usesReleases()) {
                throw new BusinessException("У проєкті Kanban завдання не прив'язуються до релізів");
            }
            boolean belongs = versions.findByProject(projectId).stream()
                    .anyMatch(v -> task.getVersionId().equals(v.getId()));
            if (!belongs) {
                throw new BusinessException("Обраний реліз не належить цьому проєкту");
            }
        }
    }
}
