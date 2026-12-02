package com.projectmanager.model;

import java.util.EnumSet;
import java.util.Set;

/** Стан «В роботі»: дозволяє повернення до «До виконання» або завершення «Готово». */
final class InProgressState extends TaskState {
    @Override public TaskStatus getStatus() { return TaskStatus.IN_PROGRESS; }
    @Override public Set<TaskStatus> allowedTransitions() { return EnumSet.of(TaskStatus.TODO, TaskStatus.DONE); }
}
