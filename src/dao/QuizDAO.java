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
        
    }

    @Override
    public boolean update(Quiz quiz) {
       
    }

    @Override
    public boolean delete(int id) {
        
    }

}
