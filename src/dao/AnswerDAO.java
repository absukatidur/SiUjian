package dao;

import exception.DataAccessException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.Answer;
import model.Attempt;
import model.Question;

public class AnswerDAO {
    
    private Connection conn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Memuat jawaban sebuah attempt. Soal dan opsi diambil dari
     * attempt.getQuiz().getQuestions(), jadi soal harus sudah dimuat.
     */
    public List<Answer> findByAttempt(Attempt attempt) {
        List<Question> daftarSoal = new ArrayList<>(attempt.getQuiz().getQuestions());
        List<Answer> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(
                "SELECT id_question, id_option FROM answers WHERE id_attempt = ?")) {
            ps.setInt(1, attempt.getIdAttempt());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int idQuestion = rs.getInt("id_question");
                    Question q = null;
                    for (Question item : daftarSoal) {
                        if (item.getIdQuestion() == idQuestion) {
                            q = item;
                            break;
                        }
                    }
                    if (q == null) {
                        continue;
                    }
                    int idOption = rs.getInt("id_option");
                    list.add(new Answer(q, rs.wasNull() ? null : q.findOption(idOption)));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal membaca jawaban: " + e.getMessage(), e);
        }
        return list;
    }

    /** Menyimpan jawaban baru atau mengganti jawaban lama untuk soal yang sama. */
    public boolean upsert(int idAttempt, Answer answer) {
        String sql = "INSERT INTO answers (id_attempt, id_question, id_option) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE id_option = VALUES(id_option)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, idAttempt);
            ps.setInt(2, answer.getQuestion().getIdQuestion());
            if (answer.getSelectedOption() == null) {
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(3, answer.getSelectedOption().getIdOption());
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menyimpan jawaban: " + e.getMessage(), e);
        }
    }
}
