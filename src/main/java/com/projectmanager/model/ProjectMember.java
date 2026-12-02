package com.projectmanager.model;

<<<<<<< HEAD
/** Учасник проєкту разом з його роллю в цьому проєкті. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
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
