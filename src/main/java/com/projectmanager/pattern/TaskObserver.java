package com.projectmanager.pattern;

import com.projectmanager.model.Task;
import com.projectmanager.model.TaskStatus;

@FunctionalInterface
public interface TaskObserver {
    void onStatusChanged(Task task, TaskStatus from, TaskStatus to);
}
