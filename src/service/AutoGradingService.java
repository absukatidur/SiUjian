package service;

import model.Answer;
import model.Attempt;
import model.Question;

public class AutoGradingService implements Grading {

    /*Nilai = (jml bobot soal yg dijawab bener / total bobot) x 100
    Soal yg ga dijawab = salah*/
    @Override
    public double grade(Attempt attempt) {
        int totalBobot = 0;
        int bobotBenar = 0;
        for (Question q : attempt.getQuiz().getQuestions()) {
            totalBobot += q.getBobot();
            Answer a = attempt.getAnswer(q);
            if (q.checkAnswer(a)) {
                bobotBenar += q.getBobot();
            }
        }
        if (totalBobot == 0) {
            return 0;
        }
        double nilai = bobotBenar * 100.0 / totalBobot;
        return Math.round(nilai * 100.0) / 100.0;
    }
}
