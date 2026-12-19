package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.PilihanGanda;
import model.Question;
import model.QuestionOption;
import model.TipeSoal;

/**
 * Pemetaan spesialisasi "single table":
 * PilihanGanda dan BenarSalah disimpan di tabel questions, dibedakan kolom tipe_soal.
 */
public class QuestionDAO implements BaseDAO<Question> {

    @Override
    public Question findById(int id) {
        List<Question> list = load("WHERE q.id_question = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<Question> findAll() {
        return load("");
    }

    /** Soal beserta pilihan jawabannya, urut sesuai kolom urutan. */
    public List<Question> findByQuiz(int idQuiz) {
        return load("WHERE q.id_quiz = ?", idQuiz);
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

    /** Mengganti seluruh pilihan jawaban sebuah soal. */
    public boolean saveOptions(Question question) {
        return DatabaseConnection.getInstance().transaction(c -> {
            replaceOptions(c, question);
            return true;
        });
    }

    private void replaceOptions(Connection c, Question question) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM question_options WHERE id_question = ?")) {
            ps.setInt(1, question.getIdQuestion());
            ps.executeUpdate();
        }
        insertOptions(c, question);
    }

    private void insertOptions(Connection c, Question question) throws SQLException {
        String sql = "INSERT INTO question_options (id_question, teks_pilihan, is_correct) VALUES (?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (QuestionOption o : question.getOptions()) {
                ps.setInt(1, question.getIdQuestion());
                ps.setString(2, o.getTeksPilihan());
                ps.setBoolean(3, o.isCorrect());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        o.setIdOption(rs.getInt(1));
                    }
                }
            }
        }
    }

    private boolean isAcak(Question q) {
        return q instanceof PilihanGanda pg && pg.isAcakOpsi();
    }

    private List<Question> load(String where, Object... params) {
        List<Question> listSoal = new ArrayList<>();
        String sqlSoal = "SELECT q.* FROM questions q " + where + " ORDER BY q.id_quiz, q.urutan, q.id_question";
        String sqlOpsi = "SELECT o.* FROM question_options o JOIN questions q ON q.id_question = o.id_question "
                + where + " ORDER BY o.id_option";
        try {
            try (PreparedStatement ps = conn().prepareStatement(sqlSoal)) {
                bind(ps, params);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Question q = Question.create(TipeSoal.valueOf(rs.getString("tipe_soal")));
                        q.setIdQuestion(rs.getInt("id_question"));
                        q.setIdQuiz(rs.getInt("id_quiz"));
                        q.setPertanyaan(rs.getString("pertanyaan"));
                        q.setBobot(rs.getInt("bobot"));
                        q.setUrutan(rs.getInt("urutan"));
                        if (q instanceof PilihanGanda pg) {
                            pg.setAcakOpsi(rs.getBoolean("acak_opsi"));
                        }
                        listSoal.add(q);
                    }
                }
            }
            try (PreparedStatement ps = conn().prepareStatement(sqlOpsi)) {
                bind(ps, params);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int idQuestion = rs.getInt("id_question");
                        for (Question q : listSoal) {
                            if (q.getIdQuestion() == idQuestion) {
                                q.addOption(new QuestionOption(rs.getInt("id_option"),
                                        rs.getString("teks_pilihan"), rs.getBoolean("is_correct")));
                                break;
                            }
                        }
                    }
                }
            }
        } catch (SQLException e) {
            throw wrap("membaca data soal", e);
        }
        return listSoal;
    }

    private void bind(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }
}
