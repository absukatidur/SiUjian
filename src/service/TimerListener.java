package service;

/** Observer yang menerima kabar dari QuizTimer. */
public interface TimerListener {

    void onTick(long sisaDetik);

    void onTimeUp();
}
