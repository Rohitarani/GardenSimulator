package com.gardensimulator.gardensimulator;

import java.util.ArrayList;
import java.util.HashMap;

public class GardenSimulationAPI {
    private static final long ONE_HOUR_MILLIS = 60 * 60 * 1000;

    private Garden garden;
    private DayTimer timer;

    public synchronized void initializeGarden() {
        try {
            GardenLog.startNewLog();
            garden = new Garden();
            ConfigReader.loadGarden(garden);
            GardenLog.write(garden.getDay(), "INITIALIZE", "" + garden.countAlivePlants(),
                    garden.countAlivePlants(), "Garden initialized. Day 1 begins.");

            if (timer != null) {
                timer.stop();
            }
            timer = new DayTimer(this, ONE_HOUR_MILLIS);
            timer.start();
        } catch (Exception e) {
            System.out.println("initializeGarden problem: " + e.getMessage());
        }
    }

    public synchronized HashMap<String, Object> getPlants() {
        ArrayList<String> names = new ArrayList<String>();
        ArrayList<Integer> water = new ArrayList<Integer>();
        ArrayList<ArrayList<String>> parasites = new ArrayList<ArrayList<String>>();

        try {
            makeSureGardenExists();
            ArrayList<Plant> plants = garden.getPlants();
            for (int i = 0; i < plants.size(); i++) {
                Plant p = plants.get(i);

                if (p.isAlive() && !names.contains(p.getSpecies())) {
                    names.add(p.getSpecies());
                    water.add(p.getWaterRequirement());
                    parasites.add(p.getParasites());
                }
            }
            GardenLog.write(garden.getDay(), "GET_PLANTS", "" + names.size(), garden.countAlivePlants(),
                    "Species alive: " + String.join(" ", names));
        } catch (Exception e) {
            logError("getPlants", e);
        }

        HashMap<String, Object> result = new HashMap<String, Object>();
        result.put("plants", names);
        result.put("waterRequirement", water);
        result.put("parasites", parasites);
        return result;
    }

    public synchronized void randomWeather() {
        try {
            makeSureGardenExists();
            garden.randomWeather();
        } catch (Exception e) {
            logError("randomWeather", e);
        }
    }

    public synchronized void rain(int amount) {
        try {
            makeSureGardenExists();
            garden.rain(amount);
        } catch (Exception e) {
            logError("rain", e);
        }
    }

    public synchronized void temperature(int degrees) {
        try {
            makeSureGardenExists();
            garden.setTemperature(degrees);
        } catch (Exception e) {
            logError("temperature", e);
        }
    }

    public synchronized void parasite(String parasiteName) {
        try {
            makeSureGardenExists();
            garden.parasite(parasiteName);
        } catch (Exception e) {
            logError("parasite", e);
        }
    }

    public void parasites(String parasiteName) {
        parasite(parasiteName);
    }

    public synchronized void getState() {
        try {
            makeSureGardenExists();
            garden.logState();
        } catch (Exception e) {
            logError("getState", e);
        }
    }

    public void getStatus() {
        getState();
    }

    public synchronized void endDay() {
        try {
            makeSureGardenExists();
            garden.endDay();
        } catch (Exception e) {
            logError("endDay", e);
        }
    }

    public synchronized void addPlant(Plant plant) {
        try {
            makeSureGardenExists();
            garden.addPlant(plant);
        } catch (Exception e) {
            logError("addPlant", e);
        }
    }

    public synchronized void startEmptyGarden() {
        try {
            if (timer != null) {
                timer.stop();
                timer = null;
            }
            GardenLog.startNewLog();
            garden = new Garden();
            GardenLog.write(garden.getDay(), "INITIALIZE", "0", 0,
                    "Empty garden started from the screen. Plant, then press Start garden.");
        } catch (Exception e) {
            System.out.println("startEmptyGarden problem: " + e.getMessage());
        }
    }

    public synchronized void activateSprinklers() {
        try {
            makeSureGardenExists();
            garden.activateSprinklers();
        } catch (Exception e) {
            logError("activateSprinklers", e);
        }
    }

    public synchronized void activateClimateControl() {
        try {
            makeSureGardenExists();
            garden.activateClimateControl();
        } catch (Exception e) {
            logError("activateClimateControl", e);
        }
    }

    public synchronized void applyPesticide() {
        try {
            makeSureGardenExists();
            garden.applyPesticide();
        } catch (Exception e) {
            logError("applyPesticide", e);
        }
    }

    public synchronized void startClock(long dayLengthMillis) {
        makeSureGardenExists();
        if (dayLengthMillis <= 0) {
            GardenLog.write(garden.getDay(), "CLOCK", "" + dayLengthMillis, garden.countAlivePlants(),
                    "Ignored: day length must be more than 0 milliseconds");
            return;
        }
        if (timer != null) {
            timer.stop();
        }
        timer = new DayTimer(this, dayLengthMillis);
        timer.start();
    }

    public synchronized void stopClock() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }

    public synchronized Garden getGarden() {
        makeSureGardenExists();
        return garden;
    }

    private void makeSureGardenExists() {
        if (garden == null) {
            initializeGarden();
        }
    }

    private void logError(String method, Exception e) {
        int day = 0;
        int alive = 0;
        if (garden != null) {
            day = garden.getDay();
            alive = garden.countAlivePlants();
        }
        GardenLog.write(day, "ERROR", method, alive, "Problem in " + method + "(): " + e.getMessage());
    }
}
