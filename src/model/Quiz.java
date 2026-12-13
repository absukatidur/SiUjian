package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Quiz {

    private int idQuiz;
    private String judul;
    private String deskripsi;
    private int durasiMenit;
    private LocalDateTime waktuBuka;
    private LocalDateTime waktuTutup;
    private StatusQuiz status = StatusQuiz.DRAFT;
    private Dosen dosen;
    private List<Question> questions = new ArrayList<>();
    /** Jumlah soal dari database, dipakai saat daftar soal belum dimuat. */
    private int jumlahSoal;

    public void addQuestion(Question q) {
        questions.add(q);
    }

    public void removeQuestion(Question q) {
        questions.remove(q);
    }

    /** Ujian bisa dikerjakan jika sudah dipublikasikan dan berada dalam jadwal. */
    public boolean isTersedia(LocalDateTime waktu) {
        return status == StatusQuiz.PUBLISHED
                && waktuBuka != null && waktuTutup != null
                && !waktu.isBefore(waktuBuka)
                && waktu.isBefore(waktuTutup);
    }

    public int getTotalBobot() {
        int total = 0;
        for (Question q : questions) {
            total += q.getBobot();
        }
        return total;
    }

    public int getJumlahSoal() {
        return questions.isEmpty() ? jumlahSoal : questions.size();
    }

    public void setJumlahSoal(int jumlahSoal) {
        this.jumlahSoal = jumlahSoal;
    }

    public int getIdQuiz() {
        return idQuiz;
    }

    public void setIdQuiz(int idQuiz) {
        this.idQuiz = idQuiz;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public int getDurasiMenit() {
        return durasiMenit;
    }

    public void setDurasiMenit(int durasiMenit) {
        this.durasiMenit = durasiMenit;
    }

    public LocalDateTime getWaktuBuka() {
        return waktuBuka;
    }

    public void setWaktuBuka(LocalDateTime waktuBuka) {
        this.waktuBuka = waktuBuka;
    }

    public LocalDateTime getWaktuTutup() {
        return waktuTutup;
    }

    public void setWaktuTutup(LocalDateTime waktuTutup) {
        this.waktuTutup = waktuTutup;
    }

    public StatusQuiz getStatus() {
        return status;
    }

    public void setStatus(StatusQuiz status) {
        this.status = status;
    }

    public Dosen getDosen() {
        return dosen;
    }

    public void setDosen(Dosen dosen) {
        this.dosen = dosen;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public void setQuestions(List<Question> questions) {
        this.questions = new ArrayList<>(questions);
    }

    @Override
    public String toString() {
        return judul;
    }
}
