package com.projectmanager.model;


/** Observer: отримує сповіщення про переміщення картки між колонками. */
@FunctionalInterface
public interface TaskObserver {
    void onStatusChanged(Task task, TaskStatus from, TaskStatus to);
}
