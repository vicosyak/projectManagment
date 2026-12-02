package com.projectmanager.pattern;

import java.util.List;

public interface ProjectComponent {

    String getName();

    int getTotalTasks();

    int getDoneTasks();

    List<ProjectComponent> getChildren();

    boolean isLeaf();

    default double getProgress() {
        int total = getTotalTasks();
        return total == 0 ? 0 : (double) getDoneTasks() / total;
    }

    default int getProgressPercent() {
        return (int) Math.round(getProgress() * 100);
    }
}
