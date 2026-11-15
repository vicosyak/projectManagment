package com.projectmanager.controller;

import com.projectmanager.model.Iteration;
import com.projectmanager.model.Project;
import com.projectmanager.model.User;
import com.projectmanager.model.Version;

import java.util.List;

public interface ProjectView {
    void onProjectCreated(Project project);
    void renderProjects(List<Project> projects);
    void onMemberAdded(Project project, User member);
    void onMemberRemoved(Project project, User member);
    void onIterationCreated(Project project, Iteration iteration);
    void onVersionCreated(Project project, Version version);
    void showError(String message);
}
