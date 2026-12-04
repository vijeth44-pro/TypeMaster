package com.typemaster.service;

/**
 * Tracks elapsed and remaining test time using a monotonic nanosecond clock.
 * Immune to UI frame drops or wall-clock adjustments.
 */
public class TimerManager {

    private long startNanoTime;
    private long endNanoTime;
    private boolean running;
    private boolean finished;

    public void start() {
        if (!running && !finished) {
            this.startNanoTime = System.nanoTime();
            this.running = true;
        }
    }

    public void stop() {
        if (running) {
            this.endNanoTime = System.nanoTime();
            this.running = false;
            this.finished = true;
        }
    }

    public void reset() {
        this.startNanoTime = 0L;
        this.endNanoTime = 0L;
        this.running = false;
        this.finished = false;
    }

    public boolean isRunning() {
        return running;
    }

    public boolean hasStarted() {
        return running || finished;
    }

    public long getElapsedNanos() {
        if (!hasStarted()) {
            return 0L;
        }
        long currentEnd = running ? System.nanoTime() : endNanoTime;
        return Math.max(0L, currentEnd - startNanoTime);
    }

    public double getElapsedSeconds() {
        return getElapsedNanos() / 1_000_000_000.0;
    }

    public double getElapsedMinutes() {
        return getElapsedSeconds() / 60.0;
    }

    public double getRemainingSeconds(int targetDurationSeconds) {
        if (targetDurationSeconds <= 0) {
            return 0.0;
        }
        return Math.max(0.0, targetDurationSeconds - getElapsedSeconds());
    }

    public boolean isTimeUp(int targetDurationSeconds) {
        return hasStarted() && getElapsedSeconds() >= targetDurationSeconds;
    }

    public String formatRemaining(int targetDurationSeconds) {
        int remaining = (int) Math.ceil(getRemainingSeconds(targetDurationSeconds));
        int mins = remaining / 60;
        int secs = remaining % 60;
        return String.format("%02d:%02d", mins, secs);
    }
}
