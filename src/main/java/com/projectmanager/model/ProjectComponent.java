package com.projectmanager.model;

import java.util.List;

/**
 * Composite: спільний інтерфейс для завдання (листок) і для груп — проєкту, ітерації, беклогу (контейнери).
 * Метрики кожного рівня обчислюються рекурсивно з вкладених елементів, без перевірок типів.
 */
public interface ProjectComponent {

    String getName();

    int getTotalTasks();

    int getDoneTasks();

    /** Вкладені елементи; для листка порожній список. */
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
