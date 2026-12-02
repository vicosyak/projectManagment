package com.projectmanager.controller;

import com.projectmanager.model.Task;
import com.projectmanager.model.TaskStatus;
<<<<<<< HEAD
import com.projectmanager.model.TaskObserver;
=======
import com.projectmanager.pattern.TaskObserver;
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96

import java.util.List;
import java.util.Map;

<<<<<<< HEAD
/** Подання дошки: малює колонки й одночасно є спостерігачем за змінами карток. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
public interface BoardView extends TaskObserver {
    void renderBoard(Map<TaskStatus, List<Task>> columns);
    void showError(String message);
}
