package com.projectmanager.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Контейнер Composite: проєкт, ітерація (спринт) або беклог,
 * що містить завдання ({@link TaskLeaf}) та/або вкладені контейнери.
 * <p>
 * Прогрес кожного рівня підраховується рекурсивно: суми дочірніх елементів
 * агрегуються без перевірок типів — це і є перевага патерну Composite.
 */
public class CompositeNode implements ProjectComponent {

    public enum Type { PROJECT, ITERATION, BACKLOG }

    private final Type type;
    private final String name;
    private final List<ProjectComponent> children = new ArrayList<>();

    public CompositeNode(Type type, String name) {
        this.type = type;
        this.name = name;
    }

    public Type getType() {
        return type;
    }

    /** Додає дочірній елемент і повертає {@code this} для fluent-ланцюжків. */
    public CompositeNode add(ProjectComponent component) {
        children.add(component);
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getTotalTasks() {
        return children.stream().mapToInt(ProjectComponent::getTotalTasks).sum();
    }

    @Override
    public int getDoneTasks() {
        return children.stream().mapToInt(ProjectComponent::getDoneTasks).sum();
    }

    @Override
    public List<ProjectComponent> getChildren() {
        return Collections.unmodifiableList(children);
    }

    @Override
    public boolean isLeaf() {
        return false;
    }
}
