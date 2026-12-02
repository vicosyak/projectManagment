package com.projectmanager.dao;

import com.projectmanager.DatabaseManager;
import com.projectmanager.model.Methodology;
import com.projectmanager.model.Project;
import com.projectmanager.model.ProjectMember;
import com.projectmanager.model.Role;
import com.projectmanager.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

<<<<<<< HEAD
/** DAO для проєктів та їхніх учасників (project_members). */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
public class ProjectRepository {

    private static final String SELECT_PROJECT =
            "SELECT p.id, p.name, p.description, p.methodology, p.manager_id, u.full_name "
                    + "FROM projects p JOIN users u ON u.id = p.manager_id ";

    private Connection conn() throws SQLException {
        return DatabaseManager.getInstance().getConnection();
    }

<<<<<<< HEAD
    /** Зберігає проєкт і в тій самій транзакції додає автора до команди як менеджера. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    public Project save(Project project) {
        return Transactions.execute("Не вдалося зберегти проєкт", c -> {
            String insertProject = "INSERT INTO projects (name, description, methodology, manager_id) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = c.prepareStatement(insertProject, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, project.getName());
                ps.setString(2, project.getDescription());
                ps.setString(3, project.getMethodology().name());
                ps.setInt(4, project.getManagerId());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        project.setId(keys.getInt(1));
                    }
                }
            }
            String insertMember = "INSERT INTO project_members (project_id, user_id, role) VALUES (?, ?, 'MANAGER')";
            try (PreparedStatement ps = c.prepareStatement(insertMember)) {
                ps.setInt(1, project.getId());
                ps.setInt(2, project.getManagerId());
                ps.executeUpdate();
            }
            return project;
        });
    }

<<<<<<< HEAD
    /** Проєкти, до яких користувач має доступ (він автор або доданий учасник). */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    public List<Project> findAllForUser(int userId) {
        String sql = SELECT_PROJECT + "JOIN project_members pm ON pm.project_id = p.id WHERE pm.user_id = ? ORDER BY p.id";
        List<Project> result = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapProject(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося отримати список проєктів", e);
        }
    }

    public Optional<Project> findById(int projectId) {
        try (PreparedStatement ps = conn().prepareStatement(SELECT_PROJECT + "WHERE p.id = ?")) {
            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapProject(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося прочитати проєкт " + projectId, e);
        }
    }

    public List<ProjectMember> findMembers(int projectId) {
        String sql = "SELECT u.id, u.email, u.full_name, u.role AS user_role, pm.role AS member_role "
                + "FROM project_members pm JOIN users u ON u.id = pm.user_id "
                + "WHERE pm.project_id = ? ORDER BY pm.role, u.full_name";
        List<ProjectMember> result = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    User user = new User(rs.getInt("id"), rs.getString("email"), "",
                            rs.getString("full_name"), Role.valueOf(rs.getString("user_role")));
                    result.add(new ProjectMember(user, Role.valueOf(rs.getString("member_role"))));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося отримати учасників проєкту", e);
        }
    }

<<<<<<< HEAD
    /** Роль користувача в проєкті; порожньо, якщо він не є учасником. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    public Optional<Role> getMemberRole(int projectId, int userId) {
        String sql = "SELECT role FROM project_members WHERE project_id = ? AND user_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(Role.valueOf(rs.getString("role"))) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося перевірити доступ до проєкту", e);
        }
    }

    public void addMember(int projectId, int userId, Role role) {
        String sql = "INSERT INTO project_members (project_id, user_id, role) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ps.setInt(2, userId);
            ps.setString(3, role.name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося додати учасника", e);
        }
    }

<<<<<<< HEAD
    /** Видаляє учасника з команди; його завдання в цьому проєкті стають непризначеними. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    public boolean removeMember(int projectId, int userId) {
        return Transactions.execute("Не вдалося видалити учасника", c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE tasks SET assignee_id = NULL WHERE project_id = ? AND assignee_id = ?")) {
                ps.setInt(1, projectId);
                ps.setInt(2, userId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "DELETE FROM project_members WHERE project_id = ? AND user_id = ?")) {
                ps.setInt(1, projectId);
                ps.setInt(2, userId);
                return ps.executeUpdate() > 0;
            }
        });
    }

<<<<<<< HEAD
    /** Видаляє проєкт; завдання, версії, ітерації та учасники видаляються каскадно на рівні БД. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    public boolean delete(int projectId) {
        try (PreparedStatement ps = conn().prepareStatement("DELETE FROM projects WHERE id = ?")) {
            ps.setInt(1, projectId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося видалити проєкт " + projectId, e);
        }
    }

    private Project mapProject(ResultSet rs) throws SQLException {
        Project project = new Project(rs.getString("name"), rs.getString("description"),
                Methodology.valueOf(rs.getString("methodology")), rs.getInt("manager_id"));
        project.setId(rs.getInt("id"));
        project.setManagerName(rs.getString("full_name"));
        return project;
    }
}
