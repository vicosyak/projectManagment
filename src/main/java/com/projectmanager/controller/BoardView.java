package com.projectmanager.controller;

import com.projectmanager.model.Task;
import com.projectmanager.model.TaskStatus;
import com.projectmanager.pattern.TaskObserver;

import java.util.List;
import java.util.Map;

public interface BoardView extends TaskObserver {
    void renderBoard(Map<TaskStatus, List<Task>> columns);
    void showError(String message);
}
