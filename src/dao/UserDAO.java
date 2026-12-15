package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Admin;
import model.Dosen;
import model.Mahasiswa;
import model.Role;
import model.User;

/**
 * Pemetaan spesialisasi "table per subclass":
 * data umum di tabel users, data khusus di tabel mahasiswa / dosen / admin.
 */
public class UserDAO implements BaseDAO<User> {

    private static final String SELECT_BASE =
            "SELECT u.id_user, u.nama, u.username, u.password_hash, u.role, m.nim, d.nip "
            + "FROM users u "
            + "LEFT JOIN mahasiswa m ON m.id_user = u.id_user "
            + "LEFT JOIN dosen d ON d.id_user = u.id_user ";

    @Override
    public User findById(int id) {
        return findOne(SELECT_BASE + "WHERE u.id_user = ?", id);
    }

    public User findByUsername(String username) {
        return findOne(SELECT_BASE + "WHERE u.username = ?", username);
    }

    @Override
    public List<User> findAll() {
        return findMany(SELECT_BASE + "ORDER BY u.nama");
    }

    public List<User> findByRole(Role role) {
        return findMany(SELECT_BASE + "WHERE u.role = ? ORDER BY u.nama", role.name());
    }