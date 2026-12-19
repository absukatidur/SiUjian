package service;

import dao.AnswerDAO;
import dao.AttemptDAO;
import dao.QuestionDAO;
import dao.QuizDAO;
import exception.UjianTidakTersediaException;
import exception.WaktuHabisException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.Answer;
import model.Attempt;
import model.Mahasiswa;
import model.Question;
import model.Quiz;
import model.StatusAttempt;
import model.StatusQuiz;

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

    public void simpanJawaban(Attempt attempt, Answer answer) throws WaktuHabisException {
        if (attempt.getStatus() != StatusAttempt.IN_PROGRESS || attempt.isExpired()) {
            throw new WaktuHabisException("Waktu ujian sudah habis, jawaban tidak bisa diubah.");
        }
        answerDAO.upsert(attempt.getIdAttempt(), answer);
        attempt.addAnswer(answer);
    }

    /** Menilai dan menutup attempt. Aman dipanggil dua kali. */
    public double submitUjian(Attempt attempt, StatusAttempt status) {
        if (attempt.getStatus() != StatusAttempt.IN_PROGRESS) {
            return attempt.getNilai() == null ? 0 : attempt.getNilai();
        }
        double nilai = grading.grade(attempt);
        attempt.selesai(status, nilai);
        attemptDAO.update(attempt);
        return nilai;
    }

    public List<Attempt> getRiwayat(Mahasiswa mhs) {
        List<Attempt> list = attemptDAO.findByMahasiswa(mhs.getIdUser());
        finalisasiYangKedaluwarsa(list);
        return list;
    }

    public List<Attempt> getHasilUjian(Quiz quiz) {
        List<Attempt> list = attemptDAO.findByQuiz(quiz.getIdQuiz());
        finalisasiYangKedaluwarsa(list);
        return list;
    }

    /**
     * Attempt yang ditinggal (aplikasi ditutup) dan waktunya sudah habis,
     * atau ujiannya sudah ditutup dosen, dinilai otomatis dengan status TIMEOUT.
     */
    private void finalisasiYangKedaluwarsa(List<Attempt> list) {
        List<Quiz> cache = new ArrayList<>();
        for (Attempt a : list) {
            if (a.getStatus() == StatusAttempt.IN_PROGRESS
                    && (a.isExpired() || a.getQuiz().getStatus() == StatusQuiz.CLOSED)) {
                int idQuiz = a.getQuiz().getIdQuiz();
                Quiz lengkap = null;
                for (Quiz q : cache) {
                    if (q.getIdQuiz() == idQuiz) {
                        lengkap = q;
                        break;
                    }
                }
                if (lengkap == null) {
                    lengkap = muatQuizLengkap(idQuiz);
                    if (lengkap != null) {
                        cache.add(lengkap);
                    }
                }
                siapkanAttempt(a, lengkap, a.getMahasiswa());
                submitUjian(a, StatusAttempt.TIMEOUT);
            }
        }
    }

    private Quiz muatQuizLengkap(int idQuiz) {
        Quiz q = quizDAO.findById(idQuiz);
        if (q != null) {
            List<Question> soal = questionDAO.findByQuiz(idQuiz);
            q.setQuestions(soal);
        }
        return q;
    }

    private void siapkanAttempt(Attempt a, Quiz lengkap, Mahasiswa mhs) {
        a.setQuiz(lengkap);
        a.setMahasiswa(mhs);
        for (Answer ans : answerDAO.findByAttempt(a)) {
            a.addAnswer(ans);
        }
    }
}
