package com.projectmanager.model;

public enum TaskStatus {
    TODO("До виконання"),
    IN_PROGRESS("В роботі"),
    DONE("Готово");

    private final String title;

    TaskStatus(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
