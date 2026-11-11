package com.projectmanager.model;

public enum RupPhase {
    INCEPTION("Початок"),
    ELABORATION("Уточнення"),
    CONSTRUCTION("Конструювання"),
    TRANSITION("Передача");

    private final String title;

    RupPhase(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
