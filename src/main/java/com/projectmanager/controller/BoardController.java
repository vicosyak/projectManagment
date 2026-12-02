package com.projectmanager.controller;

import com.projectmanager.dao.DataAccessException;
import com.projectmanager.model.Project;
import com.projectmanager.model.Task;
import com.projectmanager.model.TaskFilter;
import com.projectmanager.model.TaskStatus;
import com.projectmanager.model.User;
import com.projectmanager.model.ProjectComponent;
import com.projectmanager.service.BusinessException;
import com.projectmanager.service.TaskService;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BoardController {

    private final TaskService service;
    private final BoardView view;
    private final User actor;

    public BoardController(TaskService service, BoardView view, User actor) {
        this.service = service;
        this.view = view;
        this.actor = actor;
    }

    /** Завантажує завдання проєкту за фільтром, групує за колонками, підписує view на картки й малює дошку. */
    public Map<TaskStatus, List<Task>> loadTasks(Project project, TaskFilter filter) {
        Map<TaskStatus, List<Task>> columns = new EnumMap<>(TaskStatus.class);
        for (TaskStatus s : TaskStatus.values()) {
            columns.put(s, new ArrayList<>());
        }
        try {
            for (Task task : service.loadTasks(project, actor, filter)) {
                task.addObserver(view);
                columns.get(task.getStatus()).add(task);
            }
            view.renderBoard(columns);
        } catch (BusinessException | DataAccessException e) {
            view.showError(e.getMessage());
        }
        return columns;
    }

    /** Ієрархія проєкт → ітерації → завдання (Composite) з підрахованим прогресом. */
    public Optional<ProjectComponent> loadStructure(Project project) {
        try {
            ProjectComponent root = service.buildStructure(project, actor);
            return Optional.of(root);
        } catch (BusinessException | DataAccessException e) {
            view.showError(e.getMessage());
            return Optional.empty();
        }
    }

    public Optional<Task> createTask(Project project, Task task) {
        try {
            service.createTask(project, actor, task);
            task.addObserver(view);
            return Optional.of(task);
        } catch (BusinessException | IllegalArgumentException | DataAccessException e) {
            view.showError(e.getMessage());
            return Optional.empty();
        }
    }

    public boolean updateTask(Project project, Task task) {
        try {
            service.updateTask(project, actor, task);
            return true;
        } catch (BusinessException | IllegalArgumentException | DataAccessException e) {
            view.showError(e.getMessage());
            return false;
        }
    }

    /** Перетягування картки в іншу колонку. Повертає true, якщо картку переміщено. */
    public boolean handleDragAndDrop(Project project, Task task, TaskStatus newColumn) {
        if (task.getStatus() == newColumn) {
            view.showError("Завдання вже перебуває в колонці «" + newColumn.getTitle() + "»");
            return false;
        }
        try {
            service.changeStatus(project, actor, task, newColumn);
            return true;
        } catch (BusinessException | DataAccessException e) {
            view.showError(e.getMessage());
            return false;
        }
    }
}
