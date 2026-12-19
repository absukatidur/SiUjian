package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import exception.DataAccessException;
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

    @Override
    public boolean insert(User user) {
        return DatabaseConnection.getInstance().transaction(c -> {
            String sql = "INSERT INTO users (nama, username, password_hash, role) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, user.getNama());
                ps.setString(2, user.getUsername());
                ps.setString(3, user.getPasswordHash());
                ps.setString(4, user.getRole().name());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    user.setIdUser(rs.getInt(1));
                }
            }
            String sqlSub = switch (user.getRole()) {
                case MAHASISWA -> "INSERT INTO mahasiswa (id_user, nim) VALUES (?, ?)";
                case DOSEN -> "INSERT INTO dosen (id_user, nip) VALUES (?, ?)";
                case ADMIN -> "INSERT INTO admin (id_user) VALUES (?)";
            };
            try (PreparedStatement ps = c.prepareStatement(sqlSub)) {
                ps.setInt(1, user.getIdUser());
                if (user.getRole() != Role.ADMIN) {
                    ps.setString(2, user.getNomorInduk());
                }
                ps.executeUpdate();
            }
            return true;
        });
    }

    @Override
    public boolean update(User user) {
        return DatabaseConnection.getInstance().transaction(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE users SET nama = ?, username = ? WHERE id_user = ?")) {
                ps.setString(1, user.getNama());
                ps.setString(2, user.getUsername());
                ps.setInt(3, user.getIdUser());
                ps.executeUpdate();
            }
            String sqlSub = switch (user.getRole()) {
                case MAHASISWA -> "UPDATE mahasiswa SET nim = ? WHERE id_user = ?";
                case DOSEN -> "UPDATE dosen SET nip = ? WHERE id_user = ?";
                case ADMIN -> null;
            };
            if (sqlSub != null) {
                try (PreparedStatement ps = c.prepareStatement(sqlSub)) {
                    ps.setString(1, user.getNomorInduk());
                    ps.setInt(2, user.getIdUser());
                    ps.executeUpdate();
                }
            }
            return true;
        });
    }

    /** Baris di tabel subclass ikut terhapus (ON DELETE CASCADE). */
    @Override
    public boolean delete(int id) {
        try (PreparedStatement ps = conn().prepareStatement("DELETE FROM users WHERE id_user = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("menghapus akun", e);
        }
    }

    public boolean updatePassword(int idUser, String hash) {
        try (PreparedStatement ps = conn().prepareStatement(
                "UPDATE users SET password_hash = ? WHERE id_user = ?")) {
            ps.setString(1, hash);
            ps.setInt(2, idUser);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("mengubah password", e);
        }
    }

    private List<User> findMany(String sql, Object... params) {
        List<User> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw wrap("membaca data akun", e);
        }
        return list;
    }

    private User mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_user");
        String nama = rs.getString("nama");
        String username = rs.getString("username");
        User user = switch (Role.valueOf(rs.getString("role"))) {
            case MAHASISWA -> new Mahasiswa(id, nama, username, rs.getString("nim"));
            case DOSEN -> new Dosen(id, nama, username, rs.getString("nip"));
            case ADMIN -> new Admin(id, nama, username);
        };
        user.setPasswordHash(rs.getString("password_hash"));
        return user;
    }

    private User findOne(String sql, Object param) {
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setObject(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil data user.", e);
        }
    }
}