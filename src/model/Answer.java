package model;

/**
 * Jawaban mahasiswa untuk satu soal dalam satu attempt.
 * Weak entity: diidentifikasi oleh (attempt, question).
 */
public class Answer {

    private Question question;
    // null berarti soal belum/tidak dijawab. //
    private QuestionOption selectedOption;

    public Answer(Question question, QuestionOption selectedOption) {
        this.question = question;
        this.selectedOption = selectedOption;
    }

    public boolean isBenar() {
        return question.checkAnswer(this);
    }

    public Question getQuestion() {
        return question;
    }

    public void setQuestion(Question question) {
        this.question = question;
    }

    public QuestionOption getSelectedOption() {
        return selectedOption;
    }

    public void setSelectedOption(QuestionOption selectedOption) {
        this.selectedOption = selectedOption;
    }
}
