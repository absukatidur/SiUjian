package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
        return true;
    }

    @Override
    public boolean update(Question question) {
        return;
    }

    /** Pilihan jawaban ikut terhapus (ON DELETE CASCADE). */
    @Override
    public boolean delete(int id) {
        return;
    }

}
