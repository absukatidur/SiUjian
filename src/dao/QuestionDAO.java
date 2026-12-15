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

public class QuestionDAO implements BaseDAO<Question> {

    @Override
    public Question findById(int id) {
        return;
    }

    @Override
    public List<Question> findAll() {
        return ;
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
        return true;
    }

    @Override
    public boolean delete(int id) {
        return true
    }
}
