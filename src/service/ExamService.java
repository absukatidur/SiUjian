package service;

import dao.AnswerDAO;
import dao.AttemptDAO;
import dao.QuestionDAO;
import dao.QuizDAO;

/** Alur pengerjaan ujian oleh mahasiswa dan rekap hasil untuk dosen. */
public class ExamService {
    private final AttemptDAO attemptDAO = new AttemptDAO();
    private final AnswerDAO answerDAO = new AnswerDAO();
    private final QuizDAO quizDAO = new QuizDAO();
    private final QuestionDAO questionDAO = new QuestionDAO();
    private final Grading grading;

    public ExamService() {
        this(new AutoGradingService());
    }

    /** Strategi penilaian bisa diganti (dependency injection lewat interface). */
    public ExamService(Grading grading) {
        this.grading = grading;
    }
}
