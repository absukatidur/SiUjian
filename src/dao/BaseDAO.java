package dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import exception.DataAccessException;

/**
 * Kontrak CRUD generik untuk semua DAO.
 *
 * @param <T> tipe model yang dikelola
 */
public interface BaseDAO<T> {

    T findById(int id);

    List<T> findAll();

    boolean insert(T obj);

    boolean update(T obj);

    boolean delete(int id);

    default Connection conn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    default DataAccessException wrap(String aksi, SQLException e) {
        return new DataAccessException("Gagal " + aksi + ": " + e.getMessage(), e);
    }

    static Timestamp toTimestamp(LocalDateTime t) {
        return t == null ? null : Timestamp.valueOf(t);
    }

    static LocalDateTime toLocal(Timestamp t) {
        return t == null ? null : t.toLocalDateTime();
    }
}
