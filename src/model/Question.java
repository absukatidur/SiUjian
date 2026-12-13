package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import exception.ValidasiException;


public abstract class Question {

    private int idQuestion;
    private int idQuiz;
    private String pertanyaan;
    private int bobot = 1;
    private int urutan;
    private final List<QuestionOption> options = new ArrayList<>();

    /** Factory: membuat objek soal sesuai tipenya. */
    public static Question create(TipeSoal tipe) {
        return switch (tipe) {
            case PILIHAN_GANDA -> new PilihanGanda();
            case BENAR_SALAH -> new BenarSalah();
        };
    }

    public abstract TipeSoal getTipe();

    /** Validasi aturan opsi yang berbeda untuk tiap tipe soal. */
    public abstract void validasiOpsi() throws ValidasiException;

    /** Validasi yang berlaku untuk semua tipe soal. */
    protected void validasiDasar() throws ValidasiException {
        if (pertanyaan == null || pertanyaan.isBlank()) {
            throw new ValidasiException("Pertanyaan tidak boleh kosong.");
        }
        if (bobot <= 0) {
            throw new ValidasiException("Bobot soal harus lebih dari 0.");
        }
        int jumlahBenar = 0;
        for (QuestionOption o : options) {
            if (o.getTeksPilihan() == null || o.getTeksPilihan().isBlank()) {
                throw new ValidasiException("Teks pilihan jawaban tidak boleh kosong.");
            }
            if (o.isCorrect()) {
                jumlahBenar++;
            }
        }
        if (jumlahBenar != 1) {
            throw new ValidasiException("Harus ada tepat satu kunci jawaban.");
        }
    }

    public void addOption(QuestionOption option) {
        options.add(option);
    }

    public void clearOptions() {
        options.clear();
    }

    public QuestionOption getKunciJawaban() {
        for (QuestionOption o : options) {
            if (o.isCorrect()) {
                return o;
            }
        }
        return null;
    }

    public QuestionOption findOption(int idOption) {
        for (QuestionOption o : options) {
            if (o.getIdOption() == idOption) {
                return o;
            }
        }
        return null;
    }

    /** Benar jika opsi yang dipilih adalah milik soal ini dan merupakan kunci jawaban. */
    public boolean checkAnswer(Answer answer) {
        if (answer == null || answer.getSelectedOption() == null) {
            return false;
        }
        QuestionOption dipilih = answer.getSelectedOption();
        return options.contains(dipilih) && dipilih.isCorrect();
    }

    /** Urutan opsi yang ditampilkan ke mahasiswa. Bisa di-override subclass. */
    public List<QuestionOption> getOpsiUntukDitampilkan() {
        return new ArrayList<>(options);
    }

    public int getIdQuestion() {
        return idQuestion;
    }

    public void setIdQuestion(int idQuestion) {
        this.idQuestion = idQuestion;
    }

    public int getIdQuiz() {
        return idQuiz;
    }

    public void setIdQuiz(int idQuiz) {
        this.idQuiz = idQuiz;
    }

    public String getPertanyaan() {
        return pertanyaan;
    }

    public void setPertanyaan(String pertanyaan) {
        this.pertanyaan = pertanyaan;
    }

    public int getBobot() {
        return bobot;
    }

    public void setBobot(int bobot) {
        this.bobot = bobot;
    }

    public int getUrutan() {
        return urutan;
    }

    public void setUrutan(int urutan) {
        this.urutan = urutan;
    }

    public List<QuestionOption> getOptions() {
        return Collections.unmodifiableList(options);
    }
}
