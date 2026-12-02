package com.projectmanager.model;

import java.util.EnumSet;
import java.util.Set;

/** Стан «До виконання»: дозволяє перехід лише до «В роботі». */
final class TodoState extends TaskState {
    @Override public TaskStatus getStatus() { return TaskStatus.TODO; }
    @Override public Set<TaskStatus> allowedTransitions() { return EnumSet.of(TaskStatus.IN_PROGRESS); }
}
