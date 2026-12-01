package com.projectmanager.model;

/** Учасник проєкту разом з його роллю в цьому проєкті. */
public class ProjectMember {

    private final User user;
    private final Role role;

    public ProjectMember(User user, Role role) {
        this.user = user;
        this.role = role;
    }

    public User getUser() { return user; }
    public Role getRole() { return role; }
    public boolean isManager() { return role == Role.MANAGER; }

    @Override
    public String toString() {
        return user.getFullName() + " <" + user.getEmail() + ">" + (isManager() ? "  — менеджер" : "");
    }
}
