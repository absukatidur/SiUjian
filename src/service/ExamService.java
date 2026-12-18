package service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import dao.AnswerDAO;
import dao.AttemptDAO;
import dao.QuestionDAO;
import dao.QuizDAO;
import model.Attempt;
import model.Mahasiswa;
import model.Quiz;
import model.StatusAttempt;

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
    /** Ujian dalam jadwal yang belum selesai dikerjakan mahasiswa ini. */
    public List<Quiz> getUjianTersedia(Mahasiswa mhs) {
    List<Quiz> hasil = new ArrayList<>();
    for (Quiz q : quizDAO.findAvailable(LocalDateTime.now())) {
        Attempt a = attemptDAO.findByUserAndQuiz(mhs.getIdUser(), q.getIdQuiz());
            if (a == null || a.getStatus() == StatusAttempt.IN_PROGRESS) {
            hasil.add(q);
            }
        }
        return hasil;
    }
}

         /**
     * Memulai ujian baru atau melanjutkan ujian yang masih berjalan.
     * Batas waktu = waktu mulai + durasi, tetapi tidak melebihi waktu tutup ujian.
     */
    public Attempt mulaiUjian(Mahasiswa mhs, Quiz quiz) throws UjianTidakTersediaException {
        LocalDateTime now = LocalDateTime.now();
        Quiz lengkap = muatQuizLengkap(quiz.getIdQuiz());
        if (lengkap == null) {
            throw new UjianTidakTersediaException("Ujian tidak ditemukan.");
        }

        Attempt lama = attemptDAO.findByUserAndQuiz(mhs.getIdUser(), quiz.getIdQuiz());
        if (lama != null) {
            if (lama.getStatus() != StatusAttempt.IN_PROGRESS) {
                throw new UjianTidakTersediaException("Anda sudah mengerjakan ujian ini.");
            }
            siapkanAttempt(lama, lengkap, mhs);
            if (lama.isExpired() || !lengkap.isTersedia(now)) {
                double nilai = submitUjian(lama, StatusAttempt.TIMEOUT);
                throw new UjianTidakTersediaException("Waktu ujian sudah habis. Jawaban yang tersimpan "
                        + "sudah dikumpulkan otomatis dengan nilai " + nilai + ".");
            }
            return lama;
        }

        if (!lengkap.isTersedia(now)) {
            throw new UjianTidakTersediaException("Ujian belum dibuka atau sudah ditutup.");
        }
        if (lengkap.getQuestions().isEmpty()) {
            throw new UjianTidakTersediaException("Ujian ini belum memiliki soal.");
        }
        LocalDateTime batas = now.plusMinutes(lengkap.getDurasiMenit());
        if (batas.isAfter(lengkap.getWaktuTutup())) {
            batas = lengkap.getWaktuTutup();
        }
        Attempt baru = new Attempt(mhs, lengkap, now, batas);
        attemptDAO.insert(baru);
        return baru;
    }
}