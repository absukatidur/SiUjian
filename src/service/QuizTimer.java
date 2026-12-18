package service;

/**
 * Timer ujian yang berjalan di thread terpisah.
 * Setiap detik memanggil listener.onTick(); saat waktu habis memanggil listener.onTimeUp().
 * Catatan: method listener dipanggil dari thread timer, bukan dari thread GUI.
 */
public class QuizTimer implements Runnable {

    private volatile long sisaDetik;
    private volatile boolean running;
    private final TimerListener listener;
    private Thread thread;

    public QuizTimer(long sisaDetik, TimerListener listener) {
        this.sisaDetik = sisaDetik;
        this.listener = listener;
    }

    @Override
    public void run() {
        while (running && sisaDetik > 0) {
            listener.onTick(sisaDetik);
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            sisaDetik--;
        }
        if (running) {
            running = false;
            listener.onTick(0);
            listener.onTimeUp();
        }
    }

    public synchronized void start() {
        if (running) {
            return;
        }
        running = true;
        thread = new Thread(this, "QuizTimer");
        thread.setDaemon(true);
        thread.start();
    }

    public synchronized void stop() {
        running = false;
        if (thread != null) {
            thread.interrupt();
        }
    }

    public long getSisaDetik() {
        return sisaDetik;
    }

    public boolean isRunning() {
        return running;
    }
}
