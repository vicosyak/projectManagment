package com.projectmanager.pattern;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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

    public CompositeNode add(ProjectComponent component) {
        children.add(component);
        return this;
    }

    public void remove(ProjectComponent component) {
        children.remove(component);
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
