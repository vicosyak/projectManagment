package com.projectmanager.dao;

import com.projectmanager.DatabaseManager;
import com.projectmanager.model.StoredFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

<<<<<<< HEAD
/**
 * Спільний DAO для файлів у БД (вкладення завдань і артефакти версій).
 * Назви таблиці й колонки задаються лише підкласами-константами, не користувацьким введенням.
 */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
public abstract class FileRepository<T extends StoredFile> {

    private final String table;
    private final String ownerColumn;

    protected FileRepository(String table, String ownerColumn) {
        this.table = table;
        this.ownerColumn = ownerColumn;
    }

    protected abstract T create(int id, int ownerId, String fileName, long fileSize,
                                Integer uploadedById, String uploadedByName, LocalDateTime uploadedAt);

    private Connection conn() throws SQLException {
        return DatabaseManager.getInstance().getConnection();
    }

    private String selectList() {
        return "SELECT f.id, f." + ownerColumn + " AS owner_id, f.file_name, f.file_size, f.uploaded_by, "
                + "u.full_name, f.uploaded_at FROM " + table + " f LEFT JOIN users u ON u.id = f.uploaded_by ";
    }

    public T save(int ownerId, String fileName, long fileSize, InputStream content, int uploadedBy) {
        String sql = "INSERT INTO " + table + " (" + ownerColumn
                + ", file_name, file_size, content, uploaded_by) VALUES (?, ?, ?, ?, ?)";
        int newId = 0;
        try (PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, ownerId);
            ps.setString(2, fileName);
            ps.setLong(3, fileSize);
            ps.setBinaryStream(4, content, fileSize);
            ps.setInt(5, uploadedBy);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    newId = keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося зберегти файл у базі даних "
                    + "(перевірте параметр max_allowed_packet сервера MySQL)", e);
        }
        return findById(newId).orElseThrow(() -> new DataAccessException("Файл не знайдено після збереження", null));
    }

    public List<T> findByOwner(int ownerId) {
        List<T> result = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(selectList() + "WHERE f." + ownerColumn + " = ? ORDER BY f.id DESC")) {
            ps.setInt(1, ownerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(map(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося отримати список файлів", e);
        }
    }

    public Optional<T> findById(int id) {
        try (PreparedStatement ps = conn().prepareStatement(selectList() + "WHERE f.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося прочитати файл", e);
        }
    }

    /** Записує вміст файлу у вихідний потік. */
    public void copyContent(int id, OutputStream out) {
        try (PreparedStatement ps = conn().prepareStatement("SELECT content FROM " + table + " WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DataAccessException("Файл не знайдено", null);
                }
                try (InputStream in = rs.getBinaryStream(1)) {
                    in.transferTo(out);
                }
            }
        } catch (SQLException | IOException e) {
            throw new DataAccessException("Не вдалося прочитати вміст файлу", e);
        }
    }

    public boolean delete(int id) {
        try (PreparedStatement ps = conn().prepareStatement("DELETE FROM " + table + " WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося видалити файл", e);
        }
    }

    private T map(ResultSet rs) throws SQLException {
        Timestamp at = rs.getTimestamp("uploaded_at");
        return create(rs.getInt("id"), rs.getInt("owner_id"), rs.getString("file_name"), rs.getLong("file_size"),
                rs.getObject("uploaded_by", Integer.class), rs.getString("full_name"),
                at == null ? null : at.toLocalDateTime());
    }
}
