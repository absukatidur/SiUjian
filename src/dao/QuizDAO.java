package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.Dosen;
import model.Question;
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
    public boolean insert(Question question) {
        return DatabaseConnection.getInstance().transaction(c -> {
            int urutan;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT COALESCE(MAX(urutan), 0) + 1 FROM questions WHERE id_quiz = ?")) {
                ps.setInt(1, question.getIdQuiz());
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    urutan = rs.getInt(1);
                }
            }
            question.setUrutan(urutan);
            String sql = "INSERT INTO questions (id_quiz, pertanyaan, tipe_soal, bobot, urutan, acak_opsi) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, question.getIdQuiz());
                ps.setString(2, question.getPertanyaan());
                ps.setString(3, question.getTipe().name());
                ps.setInt(4, question.getBobot());
                ps.setInt(5, urutan);
                ps.setBoolean(6, isAcak(question));
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    question.setIdQuestion(rs.getInt(1));
                }
            }
            insertOptions(c, question);
            return true;
        });
    }

    @Override
    public boolean update(Question question) {
        return DatabaseConnection.getInstance().transaction(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE questions SET pertanyaan = ?, bobot = ?, acak_opsi = ? WHERE id_question = ?")) {
                ps.setString(1, question.getPertanyaan());
                ps.setInt(2, question.getBobot());
                ps.setBoolean(3, isAcak(question));
                ps.setInt(4, question.getIdQuestion());
                ps.executeUpdate();
            }
            replaceOptions(c, question);
            return true;
        });
    }

    /** Pilihan jawaban ikut terhapus (ON DELETE CASCADE). */
    @Override
    public boolean delete(int id) {
        try (PreparedStatement ps = conn().prepareStatement("DELETE FROM questions WHERE id_question = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("menghapus soal", e);
        }
    }

}
