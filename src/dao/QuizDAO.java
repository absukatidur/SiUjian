package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.Dosen;
import model.Quiz;
import model.StatusQuiz;

public class QuizDAO implements BaseDAO<Quiz> {

    private static final String SELECT_BASE =
            "SELECT q.*, u.nama AS nama_dosen, u.username AS username_dosen, d.nip, "
            + "(SELECT COUNT(*) FROM questions s WHERE s.id_quiz = q.id_quiz) AS jumlah_soal "
            + "FROM quizzes q "
            + "JOIN dosen d ON d.id_user = q.id_dosen "
            + "JOIN users u ON u.id_user = q.id_dosen ";

    @Override
    public Quiz findById(int id) {
        List<Quiz> list = findMany(SELECT_BASE + "WHERE q.id_quiz = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<Quiz> findAll() {
        return findMany(SELECT_BASE + "ORDER BY q.waktu_buka DESC");
    }

    public List<Quiz> findByDosen(int idDosen) {
        return findMany(SELECT_BASE + "WHERE q.id_dosen = ? ORDER BY q.waktu_buka DESC", idDosen);
    }

    /** Ujian yang sudah dipublikasikan dan sedang berada dalam jadwal. */
    public List<Quiz> findAvailable(LocalDateTime waktu) {
        return findMany(SELECT_BASE
                + "WHERE q.status = 'PUBLISHED' AND q.waktu_buka <= ? AND q.waktu_tutup > ? "
                + "ORDER BY q.waktu_tutup",
                BaseDAO.toTimestamp(waktu), BaseDAO.toTimestamp(waktu));
    }

    @Override
    public boolean insert(Quiz quiz) {
        String sql = "INSERT INTO quizzes (id_dosen, judul, deskripsi, durasi_menit, waktu_buka, waktu_tutup, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, quiz.getDosen().getIdUser());
            fill(ps, quiz, 2);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    quiz.setIdQuiz(rs.getInt(1));
                }
            }
            return true;
        } catch (SQLException e) {
            throw wrap("menyimpan ujian", e);
        }
    }

    @Override
    public boolean update(Quiz quiz) {
        String sql = "UPDATE quizzes SET judul = ?, deskripsi = ?, durasi_menit = ?, waktu_buka = ?, "
                + "waktu_tutup = ?, status = ? WHERE id_quiz = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            fill(ps, quiz, 1);
            ps.setInt(7, quiz.getIdQuiz());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("mengubah ujian", e);
        }
    }

    @Override
    public boolean delete(int id) {
        try (PreparedStatement ps = conn().prepareStatement("DELETE FROM quizzes WHERE id_quiz = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("menghapus ujian", e);
        }
    }

    public boolean updateStatus(int idQuiz, StatusQuiz status) {
        try (PreparedStatement ps = conn().prepareStatement(
                "UPDATE quizzes SET status = ? WHERE id_quiz = ?")) {
            ps.setString(1, status.name());
            ps.setInt(2, idQuiz);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("mengubah status ujian", e);
        }
    }

    private void fill(PreparedStatement ps, Quiz q, int start) throws SQLException {
        ps.setString(start, q.getJudul());
        ps.setString(start + 1, q.getDeskripsi());
        ps.setInt(start + 2, q.getDurasiMenit());
        ps.setTimestamp(start + 3, BaseDAO.toTimestamp(q.getWaktuBuka()));
        ps.setTimestamp(start + 4, BaseDAO.toTimestamp(q.getWaktuTutup()));
        ps.setString(start + 5, q.getStatus().name());
    }

    private List<Quiz> findMany(String sql, Object... params) {
        List<Quiz> list = new ArrayList<>();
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
            throw wrap("membaca data ujian", e);
        }
        return list;
    }

    private Quiz mapRow(ResultSet rs) throws SQLException {
        Quiz q = new Quiz();
        q.setIdQuiz(rs.getInt("id_quiz"));
        q.setJudul(rs.getString("judul"));
        q.setDeskripsi(rs.getString("deskripsi"));
        q.setDurasiMenit(rs.getInt("durasi_menit"));
        q.setWaktuBuka(BaseDAO.toLocal(rs.getTimestamp("waktu_buka")));
        q.setWaktuTutup(BaseDAO.toLocal(rs.getTimestamp("waktu_tutup")));
        q.setStatus(StatusQuiz.valueOf(rs.getString("status")));
        q.setJumlahSoal(rs.getInt("jumlah_soal"));
        q.setDosen(new Dosen(rs.getInt("id_dosen"), rs.getString("nama_dosen"),
                rs.getString("username_dosen"), rs.getString("nip")));
        return q;
    }
}
