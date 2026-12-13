package model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Attempt {

    private int idAttempt;
    private Mahasiswa mahasiswa;
    private Quiz quiz;
    private LocalDateTime waktuMulai;
    private LocalDateTime batasWaktu;
    private LocalDateTime waktuSelesai;
    private Double nilai;
    private StatusAttempt status = StatusAttempt.IN_PROGRESS;
    private final List<Answer> answers = new ArrayList<>();

    public Attempt() {
    }

    public Attempt(Mahasiswa mahasiswa, Quiz quiz, LocalDateTime waktuMulai, LocalDateTime batasWaktu) {
        this.mahasiswa = mahasiswa;
        this.quiz = quiz;
        this.waktuMulai = waktuMulai;
        this.batasWaktu = batasWaktu;
    }

    /** Menambah jawaban; jawaban lama untuk soal yang sama akan diganti. */
    public void addAnswer(Answer answer) {
        answers.removeIf(a -> a.getQuestion().getIdQuestion() == answer.getQuestion().getIdQuestion());
        answers.add(answer);
    }

    public Answer getAnswer(Question question) {
        for (Answer a : answers) {
            if (a.getQuestion().getIdQuestion() == question.getIdQuestion()) {
                return a;
            }
        }
        return null;
    }

    public boolean isDijawab(Question question) {
        Answer a = getAnswer(question);
        return a != null && a.getSelectedOption() != null;
    }

    public long getSisaDetik() {
        long sisa = Duration.between(LocalDateTime.now(), batasWaktu).getSeconds();
        return Math.max(0, sisa);
    }

    public boolean isExpired() {
        return !LocalDateTime.now().isBefore(batasWaktu);
    }

    public void selesai(StatusAttempt statusAkhir, double nilaiAkhir) {
        this.status = statusAkhir;
        this.nilai = nilaiAkhir;
        this.waktuSelesai = LocalDateTime.now();
    }

    public int getIdAttempt() {
        return idAttempt;
    }

    public void setIdAttempt(int idAttempt) {
        this.idAttempt = idAttempt;
    }

    public Mahasiswa getMahasiswa() {
        return mahasiswa;
    }

    public void setMahasiswa(Mahasiswa mahasiswa) {
        this.mahasiswa = mahasiswa;
    }

    public Quiz getQuiz() {
        return quiz;
    }

    public void setQuiz(Quiz quiz) {
        this.quiz = quiz;
    }

    public LocalDateTime getWaktuMulai() {
        return waktuMulai;
    }

    public void setWaktuMulai(LocalDateTime waktuMulai) {
        this.waktuMulai = waktuMulai;
    }

    public LocalDateTime getBatasWaktu() {
        return batasWaktu;
    }

    public void setBatasWaktu(LocalDateTime batasWaktu) {
        this.batasWaktu = batasWaktu;
    }

    public LocalDateTime getWaktuSelesai() {
        return waktuSelesai;
    }

    public void setWaktuSelesai(LocalDateTime waktuSelesai) {
        this.waktuSelesai = waktuSelesai;
    }

    /** null jika belum dinilai. */
    public Double getNilai() {
        return nilai;
    }

    public void setNilai(Double nilai) {
        this.nilai = nilai;
    }

    public StatusAttempt getStatus() {
        return status;
    }

    public void setStatus(StatusAttempt status) {
        this.status = status;
    }

    public List<Answer> getAnswers() {
        return Collections.unmodifiableList(answers);
    }
}
