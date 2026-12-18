package service;
import model.Attempt;

/*penilaian sebuah attempt */
public interface Grading {

    double grade(Attempt attempt);
}
