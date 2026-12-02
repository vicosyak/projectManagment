package com.projectmanager.service;

import com.projectmanager.dao.ProjectRepository;
import com.projectmanager.model.Project;
import com.projectmanager.model.Role;
import com.projectmanager.model.User;

/**
 * Перевірка прав доступу до проєкту.
 * <p>
 * Виділено в окремий клас, щоб уникнути дублювання однакової логіки
 * в {@link ProjectService}, {@link TaskService} та {@link FileService}.
 */
public final class AccessChecker {

    private final ProjectRepository projects;

    public AccessChecker(ProjectRepository projects) {
        this.projects = projects;
    }

    /**
     * Повертає роль актора в проєкті.
     *
     * @throws BusinessException якщо актор не є учасником проєкту
     */
    public Role requireMember(Project project, User actor) {
        return projects.getMemberRole(project.getId(), actor.getId())
                .orElseThrow(() -> new BusinessException("Ви не є учасником цього проєкту"));
    }

    /**
     * Перевіряє, що актор є менеджером проєкту.
     *
     * @param action опис дії для повідомлення про помилку, наприклад «додавати учасників»
     * @throws BusinessException якщо актор не є менеджером
     */
    public void requireManager(Project project, User actor, String action) {
        if (requireMember(project, actor) != Role.MANAGER) {
            throw new BusinessException("Лише менеджер проєкту може " + action);
        }
    }
}
