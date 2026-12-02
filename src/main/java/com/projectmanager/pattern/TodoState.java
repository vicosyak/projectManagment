package com.projectmanager.pattern;

import com.projectmanager.model.TaskStatus;

import java.util.EnumSet;
import java.util.Set;

final class TodoState implements TaskState {
    @Override public TaskStatus getStatus() { return TaskStatus.TODO; }
    @Override public Set<TaskStatus> allowedTransitions() { return EnumSet.of(TaskStatus.IN_PROGRESS); }
}
