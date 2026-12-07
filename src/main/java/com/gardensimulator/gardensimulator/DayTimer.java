package com.gardensimulator.gardensimulator;

public class DayTimer implements Runnable {
    private GardenSimulationAPI api;
    private long dayLengthMillis;
    private boolean running;
    private Thread thread;

    public DayTimer(GardenSimulationAPI api, long dayLengthMillis) {
        this.api = api;
        this.dayLengthMillis = dayLengthMillis;
        this.running = false;
    }

    public void start() {
        running = true;
        thread = new Thread(this, "DayTimer");
        thread.setDaemon(true);
        thread.start();
    }

    public void stop() {
        running = false;
        if (thread != null) {
            thread.interrupt();
        }
    }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(dayLengthMillis);
            } catch (InterruptedException ie) {
                return;
            }
            try {
                if (running) {
                    api.endDay();
                }
            } catch (Exception e) {
                System.out.println("DayTimer problem: " + e.getMessage());
            }
        }
    }
}
