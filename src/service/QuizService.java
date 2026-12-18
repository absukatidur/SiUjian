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

    public void simpanQuiz(Quiz quiz) throws ValidasiException {
        if (quiz.getJudul() == null || quiz.getJudul().isBlank()) {
            throw new ValidasiException("Judul ujian wajib diisi.");
        }
        if (quiz.getDurasiMenit() <= 0) {
            throw new ValidasiException("Durasi harus lebih dari 0 menit.");
        }
        if (quiz.getWaktuBuka() == null || quiz.getWaktuTutup() == null
                || !quiz.getWaktuTutup().isAfter(quiz.getWaktuBuka())) {
            throw new ValidasiException("Waktu tutup harus setelah waktu buka.");
        }
        if (quiz.getIdQuiz() == 0) {
            quiz.setStatus(StatusQuiz.DRAFT);
            quizDAO.insert(quiz);
        } else {
            Quiz lama = quizDAO.findById(quiz.getIdQuiz());
            if (lama == null) {
                throw new ValidasiException("Ujian tidak ditemukan.");
            }
            if (lama.getStatus() == StatusQuiz.CLOSED) {
                throw new ValidasiException("Ujian yang sudah ditutup tidak bisa diubah.");
            }
            quiz.setStatus(lama.getStatus());
            quizDAO.update(quiz);
        }
    }
}
