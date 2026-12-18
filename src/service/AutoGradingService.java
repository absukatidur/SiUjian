package service;

import model.Answer;
import model.Attempt;
import model.Question;

public class AutoGradingService implements Grading {

    /*Nilai = (jml bobot soal yg dijawab bener / total bobot) x 100
    Soal yg ga dijawab = salah*/
    @Override
    public double grade(Attempt attempt) {
        return 0;
    }
}
