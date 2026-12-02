package com.projectmanager.dao;

import com.projectmanager.DatabaseManager;
import com.projectmanager.model.Version;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class VersionRepository {

    public Version save(Version version) {
        String sql = "INSERT INTO versions (project_id, version_name) VALUES (?, ?)";
        try (PreparedStatement ps = DatabaseManager.getInstance().getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, version.getProjectId());
            ps.setString(2, version.getVersionName());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    version.setId(keys.getInt(1));
                }
            }
            return version;
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося зберегти версію", e);
        }
    }

<<<<<<< HEAD
    /** Версії проєкту, найновіші першими. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    public List<Version> findByProject(int projectId) {
        String sql = "SELECT id, project_id, version_name FROM versions "
                + "WHERE project_id = ? ORDER BY released_at DESC, id DESC";
        List<Version> result = new ArrayList<>();
        try (PreparedStatement ps = DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new Version(rs.getInt("id"), rs.getInt("project_id"), rs.getString("version_name")));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося отримати версії проєкту", e);
        }
    }
}
