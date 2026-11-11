package com.projectmanager.pattern;

import com.projectmanager.model.Task;
import com.projectmanager.model.TaskStatus;

import java.util.List;

public class TaskLeaf implements ProjectComponent {

    private final Task task;

    public TaskLeaf(Task task) {
        this.task = task;
    }

    public Task getTask() {
        return task;
    }

    @Override
    public String getName() {
        return "#" + task.getId() + " " + task.getTitle();
    }

    @Override
    public int getTotalTasks() {
        return 1;
    }

    @Override
    public int getDoneTasks() {
        return task.getStatus() == TaskStatus.DONE ? 1 : 0;
    }

    @Override
    public List<ProjectComponent> getChildren() {
        return List.of();
    }

    @Override
    public boolean isLeaf() {
        return true;
    }
}
