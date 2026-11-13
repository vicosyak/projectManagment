package com.projectmanager.dao;

import com.projectmanager.DatabaseManager;
import com.projectmanager.model.Iteration;
import com.projectmanager.model.RupPhase;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class IterationRepository {

    public Iteration save(Iteration iteration) {
        String sql = "INSERT INTO iterations (project_id, name, phase, start_date, end_date) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseManager.getInstance().getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, iteration.getProjectId());
            ps.setString(2, iteration.getName());
            ps.setString(3, iteration.getPhase() == null ? null : iteration.getPhase().name());
            ps.setDate(4, Date.valueOf(iteration.getStartDate()));
            ps.setDate(5, Date.valueOf(iteration.getEndDate()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    iteration.setId(keys.getInt(1));
                }
            }
            return iteration;
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося зберегти ітерацію", e);
        }
    }

    public List<Iteration> findByProject(int projectId) {
        String sql = "SELECT id, project_id, name, phase, start_date, end_date FROM iterations "
                + "WHERE project_id = ? ORDER BY start_date, id";
        List<Iteration> result = new ArrayList<>();
        try (PreparedStatement ps = DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String phase = rs.getString("phase");
                    result.add(new Iteration(rs.getInt("id"), rs.getInt("project_id"), rs.getString("name"),
                            phase == null ? null : RupPhase.valueOf(phase),
                            rs.getDate("start_date").toLocalDate(), rs.getDate("end_date").toLocalDate()));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося отримати ітерації проєкту", e);
        }
    }
}
