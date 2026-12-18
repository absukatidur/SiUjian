package service;

import java.time.LocalDateTime;
import java.util.List;
import dao.QuestionDAO;
import dao.QuizDAO;
import exception.ValidasiException;
import model.Dosen;
import model.Question;
import model.Quiz;
import model.StatusQuiz;

public class QuizService {

    private final QuizDAO quizDAO = new QuizDAO();
    private final QuestionDAO questionDAO = new QuestionDAO();

    /*ujian dan soal dikelola oleh dosen aja, 
    dgn aturan: soal cuma bisa diubah pas ujian masih status DRAFT,
    ujian cuma bisa dihapus pas masih  satsu DRAFT (belum pernah dikerjakan)*/

    public List<Quiz> getQuizByDosen(Dosen dosen) {
        return quizDAO.findByDosen(dosen.getIdUser());
    }

    public List<Question> getSoal(Quiz quiz) {
        List<Question> soal = questionDAO.findByQuiz(quiz.getIdQuiz());
        quiz.setQuestions(soal);
        return soal;
    }
}
