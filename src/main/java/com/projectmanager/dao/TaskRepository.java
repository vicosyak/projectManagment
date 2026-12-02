package com.projectmanager.dao;

import com.projectmanager.DatabaseManager;
import com.projectmanager.model.Task;
import com.projectmanager.model.TaskPriority;
import com.projectmanager.model.TaskStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

<<<<<<< HEAD
/** DAO для таблиці tasks: усі запити параметризовані (PreparedStatement). */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
public class TaskRepository {

    private static final String SELECT =
            "SELECT t.*, u.full_name AS assignee_name, v.version_name AS version_name, i.name AS iteration_name, "
                    + "(SELECT COUNT(*) FROM attachments a WHERE a.task_id = t.id) AS attachment_count "
                    + "FROM tasks t "
                    + "LEFT JOIN users u ON u.id = t.assignee_id "
                    + "LEFT JOIN versions v ON v.id = t.version_id "
                    + "LEFT JOIN iterations i ON i.id = t.iteration_id ";

    private Connection conn() throws SQLException {
        return DatabaseManager.getInstance().getConnection();
    }

    public Task saveTask(Task task) {
        String sql = "INSERT INTO tasks (project_id, iteration_id, version_id, assignee_id, title, description, status, priority) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, task.getProjectId());
            ps.setObject(2, task.getIterationId(), Types.INTEGER);
            ps.setObject(3, task.getVersionId(), Types.INTEGER);
            ps.setObject(4, task.getAssigneeId(), Types.INTEGER);
            ps.setString(5, task.getTitle());
            ps.setString(6, task.getDescription());
            ps.setString(7, task.getStatus().name());
            ps.setString(8, task.getPriority().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    task.setId(keys.getInt(1));
                }
            }
            return task;
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося зберегти завдання", e);
        }
    }

    public Optional<Task> findById(int id) {
        try (PreparedStatement ps = conn().prepareStatement(SELECT + "WHERE t.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося прочитати завдання " + id, e);
        }
    }

    public List<Task> getTasksByProject(int projectId) {
        List<Task> result = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(SELECT + "WHERE t.project_id = ? ORDER BY t.priority DESC, t.id")) {
            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося отримати завдання проєкту " + projectId, e);
        }
    }

    public int countByStatus(int projectId, TaskStatus status) {
        String sql = "SELECT COUNT(*) FROM tasks WHERE project_id = ? AND status = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ps.setString(2, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося порахувати завдання", e);
        }
    }

    public void updateTask(Task task) {
        if (task.getId() == null) {
            throw new IllegalArgumentException("Завдання ще не збережене в базі даних");
        }
        String sql = "UPDATE tasks SET iteration_id = ?, version_id = ?, assignee_id = ?, title = ?, description = ?, "
                + "status = ?, priority = ? WHERE id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setObject(1, task.getIterationId(), Types.INTEGER);
            ps.setObject(2, task.getVersionId(), Types.INTEGER);
            ps.setObject(3, task.getAssigneeId(), Types.INTEGER);
            ps.setString(4, task.getTitle());
            ps.setString(5, task.getDescription());
            ps.setString(6, task.getStatus().name());
            ps.setString(7, task.getPriority().name());
            ps.setInt(8, task.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося оновити завдання " + task.getId(), e);
        }
    }

    public void updateTaskStatus(int taskId, TaskStatus status) {
        try (PreparedStatement ps = conn().prepareStatement("UPDATE tasks SET status = ? WHERE id = ?")) {
            ps.setString(1, status.name());
            ps.setInt(2, taskId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося оновити статус завдання " + taskId, e);
        }
    }

    public boolean deleteTask(int taskId) {
        try (PreparedStatement ps = conn().prepareStatement("DELETE FROM tasks WHERE id = ?")) {
            ps.setInt(1, taskId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося видалити завдання " + taskId, e);
        }
    }

    private Task mapRow(ResultSet rs) throws SQLException {
        return Task.builder(rs.getInt("project_id"), rs.getString("title"))
                .id(rs.getInt("id"))
                .description(rs.getString("description"))
                .priority(TaskPriority.valueOf(rs.getString("priority")))
                .status(TaskStatus.valueOf(rs.getString("status")))
                .assigneeId(rs.getObject("assignee_id", Integer.class))
                .iterationId(rs.getObject("iteration_id", Integer.class))
                .versionId(rs.getObject("version_id", Integer.class))
                .assigneeName(rs.getString("assignee_name"))
                .iterationName(rs.getString("iteration_name"))
                .versionName(rs.getString("version_name"))
                .attachmentCount(rs.getInt("attachment_count"))
                .build();
    }
}
