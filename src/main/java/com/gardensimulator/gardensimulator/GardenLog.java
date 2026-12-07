package com.gardensimulator.gardensimulator;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class GardenLog {
    private static final String FILE_NAME = "log.txt";
    private static final int RECENT_LIMIT = 400;
    private static ArrayList<String> recentLines = new ArrayList<String>();

    public static synchronized void startNewLog() {
        recentLines.clear();
        try {
            FileWriter fw = new FileWriter(FILE_NAME);
            fw.write("DAY, EVENT, EVENT_VALUE, PLANTS_ALIVE, DETAILS\n");
            fw.flush();
            fw.close();
        } catch (IOException ioe) {
            System.out.println("Could not create " + FILE_NAME + ": " + ioe.getMessage());
        }
    }

    public static synchronized void write(int day, String event, String eventValue,
                                          int plantsAlive, String details) {
        eventValue = ("" + eventValue).replace(",", " -");
        details = ("" + details).replace(",", " -");
        String line = day + ", " + event + ", " + eventValue + ", " + plantsAlive + ", " + details;
        System.out.println(line);
        recentLines.add(line);
        if (recentLines.size() > RECENT_LIMIT) {
            recentLines.remove(0);
        }
        try {
            FileWriter fw = new FileWriter(FILE_NAME, true);
            fw.write(line + "\n");
            fw.flush();
            fw.close();
        } catch (IOException ioe) {
            System.out.println("Could not write to " + FILE_NAME + ": " + ioe.getMessage());
        }
    }

    public static synchronized ArrayList<String> getRecentLines() {
        return new ArrayList<String>(recentLines);
    }
}
