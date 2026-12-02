package com.projectmanager.model;

<<<<<<< HEAD
=======
import com.projectmanager.pattern.TaskObserver;
import com.projectmanager.pattern.TaskState;
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

<<<<<<< HEAD
/**
 * Завдання проєкту.
 * <ul>
 *   <li><b>Builder</b> — єдиний спосіб створення нового або відновлення збереженого завдання
 *       ({@code Task.builder(projectId, title)…build()}). Редагування існуючого завдання
 *       здійснюється через сеттери: Builder не застосовується, бо об'єкт уже є і валідний.</li>
 *   <li><b>State</b> — поточний стан ({@link TaskState}) інкапсулює допустимі переходи;
 *       {@code changeStatus()} делегує до стану та повертає кешований екземпляр нового стану.</li>
 *   <li><b>Observer</b> — після зміни статусу сповіщує зареєстрованих слухачів
 *       ({@link TaskObserver}), зокрема {@code MainFrame}, який додає запис у журнал Сповіщень.</li>
 * </ul>
 */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
public class Task {

    private Integer id;
    private final int projectId;
    private String title;
    private String description;
    private TaskPriority priority;
    private Integer assigneeId;
    private Integer iterationId;
    private Integer versionId;

    // назви для відображення (заповнює DAO через JOIN)
    private String assigneeName;
    private String iterationName;
    private String versionName;
    private int attachmentCount;

    private TaskState state;
    private final List<TaskObserver> observers = new CopyOnWriteArrayList<>();

    private Task(Builder b) {
        this.id = b.id;
        this.projectId = b.projectId;
        this.title = b.title;
        this.description = b.description;
        this.priority = b.priority;
        this.assigneeId = b.assigneeId;
        this.iterationId = b.iterationId;
        this.versionId = b.versionId;
        this.assigneeName = b.assigneeName;
        this.iterationName = b.iterationName;
        this.versionName = b.versionName;
        this.attachmentCount = b.attachmentCount;
        this.state = TaskState.of(b.status);
    }

    public static Builder builder(int projectId, String title) {
        return new Builder(projectId, title);
    }

<<<<<<< HEAD
    // ---- State ----
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    public TaskStatus getStatus() {
        return state.getStatus();
    }

    public boolean canChangeStatus(TaskStatus target) {
        return state.canMoveTo(target);
    }

<<<<<<< HEAD
    /** Статуси, у які завдання можна перемістити з поточного стану. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    public Set<TaskStatus> getAllowedStatuses() {
        return Collections.unmodifiableSet(state.allowedTransitions());
    }

<<<<<<< HEAD
    /** Змінює статус за правилами поточного стану; кидає IllegalStateException при забороненому переході. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    public void changeStatus(TaskStatus newStatus) {
        TaskStatus old = state.getStatus();
        state = state.moveTo(newStatus);
        notifyObservers(old, newStatus);
    }

    public void assignUser(User user) {
        this.assigneeId = user.getId();
        this.assigneeName = user.getFullName();
    }

<<<<<<< HEAD
    // ---- Observer ----
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    public void addObserver(TaskObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(TaskObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers(TaskStatus from, TaskStatus to) {
        for (TaskObserver o : observers) {
            o.onStatusChanged(this, from, to);
        }
    }

<<<<<<< HEAD
    // ---- Доступ до полів ----
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    public Integer getId()            { return id; }
    public void setId(int id)         { this.id = id; }
    public int getProjectId()         { return projectId; }
    public String getTitle()          { return title; }
    public String getDescription()    { return description; }
    public TaskPriority getPriority() { return priority; }
    public Integer getAssigneeId()    { return assigneeId; }
    public Integer getIterationId()   { return iterationId; }
    public Integer getVersionId()     { return versionId; }
    public String getAssigneeName()   { return assigneeName; }
    public String getIterationName()  { return iterationName; }
    public String getVersionName()    { return versionName; }
    public int getAttachmentCount()   { return attachmentCount; }

    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Назва завдання не може бути порожньою");
        }
        this.title = title;
    }

    public void setDescription(String description)  { this.description = description == null ? "" : description; }
    public void setPriority(TaskPriority priority)  { this.priority = priority; }
    public void setAssigneeId(Integer assigneeId)   { this.assigneeId = assigneeId; this.assigneeName = null; }
    public void setIterationId(Integer iterationId) { this.iterationId = iterationId; this.iterationName = null; }
    public void setVersionId(Integer versionId)     { this.versionId = versionId; this.versionName = null; }

    @Override
    public String toString() {
        return "Task#" + id + "[" + title + ", " + getStatus().getTitle() + ", " + priority + "]";
    }

<<<<<<< HEAD
    // ---- Builder ----
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    public static class Builder {
        private Integer id;
        private final int projectId;
        private final String title;
        private String description = "";
        private TaskPriority priority = TaskPriority.MEDIUM;
        private TaskStatus status = TaskStatus.TODO;
        private Integer assigneeId;
        private Integer iterationId;
        private Integer versionId;
        private String assigneeName;
        private String iterationName;
        private String versionName;
        private int attachmentCount;

        private Builder(int projectId, String title) {
            this.projectId = projectId;
            this.title = title;
        }

        public Builder id(Integer id)               { this.id = id; return this; }
        public Builder description(String d)        { this.description = d == null ? "" : d; return this; }
        public Builder priority(TaskPriority p)     { this.priority = p; return this; }
        public Builder status(TaskStatus s)         { this.status = s; return this; }
        public Builder assigneeId(Integer id)       { this.assigneeId = id; return this; }
        public Builder iterationId(Integer id)      { this.iterationId = id; return this; }
        public Builder versionId(Integer id)        { this.versionId = id; return this; }
        public Builder assigneeName(String name)    { this.assigneeName = name; return this; }
        public Builder iterationName(String name)   { this.iterationName = name; return this; }
        public Builder versionName(String name)     { this.versionName = name; return this; }
        public Builder attachmentCount(int count)   { this.attachmentCount = count; return this; }

        public Task build() {
            if (title == null || title.isBlank()) {
                throw new IllegalArgumentException("Назва завдання не може бути порожньою");
            }
            if (projectId <= 0) {
                throw new IllegalArgumentException("Завдання має належати існуючому проєкту");
            }
            return new Task(this);
        }
    }
}
