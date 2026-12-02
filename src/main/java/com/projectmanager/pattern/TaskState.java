package com.projectmanager.pattern;

import com.projectmanager.model.TaskStatus;

import java.util.Set;

public interface TaskState {

    TaskStatus getStatus();

    Set<TaskStatus> allowedTransitions();

    default boolean canMoveTo(TaskStatus target) {
        return allowedTransitions().contains(target);
    }

    default TaskState moveTo(TaskStatus target) {
        if (!canMoveTo(target)) {
            throw new IllegalStateException("Перехід «" + getStatus().getTitle()
                    + "» → «" + target.getTitle() + "» заборонено");
        }
        return of(target);
    }

    static TaskState of(TaskStatus status) {
        return switch (status) {
            case TODO        -> new TodoState();
            case IN_PROGRESS -> new InProgressState();
            case DONE        -> new DoneState();
        };
    }
}
