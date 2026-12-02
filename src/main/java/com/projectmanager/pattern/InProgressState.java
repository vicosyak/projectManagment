package com.projectmanager.pattern;

import com.projectmanager.model.TaskStatus;

import java.util.EnumSet;
import java.util.Set;

final class InProgressState implements TaskState {
    @Override public TaskStatus getStatus() { return TaskStatus.IN_PROGRESS; }
    @Override public Set<TaskStatus> allowedTransitions() { return EnumSet.of(TaskStatus.TODO, TaskStatus.DONE); }
}
