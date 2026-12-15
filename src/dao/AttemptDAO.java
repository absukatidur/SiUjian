package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import model.Attempt;

public class AttemptDAO implements BaseDAO<Attempt> {

    private static final String SELECT_BASE =
            "SELECT a.*, u.nama, u.username, m.nim, q.judul, q.durasi_menit, q.status AS status_quiz "
            + "FROM attempts a "
            + "JOIN mahasiswa m ON m.id_user = a.id_mahasiswa "
            + "JOIN users u ON u.id_user = a.id_mahasiswa "
            + "JOIN quizzes q ON q.id_quiz = a.id_quiz ";

     @Override
    public Attempt findById(int id) {
        List<Attempt> list = findMany(SELECT_BASE + "WHERE a.id_attempt = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<Attempt> findAll() {
        return findMany(SELECT_BASE + "ORDER BY a.waktu_mulai DESC");
    }

    public List<Attempt> findByMahasiswa(int idMahasiswa) {
        return findMany(SELECT_BASE + "WHERE a.id_mahasiswa = ? ORDER BY a.waktu_mulai DESC", idMahasiswa);
    }

    public List<Attempt> findByQuiz(int idQuiz) {
        return findMany(SELECT_BASE + "WHERE a.id_quiz = ? ORDER BY m.nim", idQuiz);
    }

    public Attempt findByUserAndQuiz(int idMahasiswa, int idQuiz) {
        List<Attempt> list = findMany(SELECT_BASE + "WHERE a.id_mahasiswa = ? AND a.id_quiz = ?",
                idMahasiswa, idQuiz);
        return list.isEmpty() ? null : list.get(0);
    }

     @Override
    public boolean insert(Attempt a) {
        String sql = "INSERT INTO attempts (id_mahasiswa, id_quiz, waktu_mulai, batas_waktu, status) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getMahasiswa().getIdUser());
            ps.setInt(2, a.getQuiz().getIdQuiz());
            ps.setTimestamp(3, BaseDAO.toTimestamp(a.getWaktuMulai()));
            ps.setTimestamp(4, BaseDAO.toTimestamp(a.getBatasWaktu()));
            ps.setString(5, a.getStatus().name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    a.setIdAttempt(rs.getInt(1));
                }
            }
            return true;
        } catch (SQLException e) {
            throw wrap("memulai ujian", e);
        }
    }

     @Override
    public boolean update(Attempt a) {
        String sql = "UPDATE attempts SET waktu_selesai = ?, nilai = ?, status = ? WHERE id_attempt = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setTimestamp(1, BaseDAO.toTimestamp(a.getWaktuSelesai()));
            if (a.getNilai() == null) {
                ps.setNull(2, Types.DECIMAL);
            } else {
                ps.setDouble(2, a.getNilai());
            }
            ps.setString(3, a.getStatus().name());
            ps.setInt(4, a.getIdAttempt());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("menyimpan hasil ujian", e);
        }
    }


}