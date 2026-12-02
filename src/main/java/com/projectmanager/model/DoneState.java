package com.projectmanager.model;

import java.util.EnumSet;
import java.util.Set;

/** Стан «Готово»: дозволяє лише повернення до «В роботі» (скасування завершення). */
final class DoneState extends TaskState {
    @Override public TaskStatus getStatus() { return TaskStatus.DONE; }
    @Override public Set<TaskStatus> allowedTransitions() { return EnumSet.of(TaskStatus.IN_PROGRESS); }
}
