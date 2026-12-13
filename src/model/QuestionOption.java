package model;

public class QuestionOption {

    private int idOption;
    private String teksPilihan;
    private boolean correct;

    public QuestionOption() {
    }

    public QuestionOption(String teksPilihan, boolean correct) {
        this.teksPilihan = teksPilihan;
        this.correct = correct;
    }

    public QuestionOption(int idOption, String teksPilihan, boolean correct) {
        this(teksPilihan, correct);
        this.idOption = idOption;
    }

    public int getIdOption() {
        return idOption;
    }

    public void setIdOption(int idOption) {
        this.idOption = idOption;
    }

    public String getTeksPilihan() {
        return teksPilihan;
    }

    public void setTeksPilihan(String teksPilihan) {
        this.teksPilihan = teksPilihan;
    }

    public boolean isCorrect() {
        return correct;
    }

    public void setCorrect(boolean correct) {
        this.correct = correct;
    }

    @Override
    public String toString() {
        return teksPilihan;
    }
}
