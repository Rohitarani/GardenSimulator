package com.gardensimulator.gardensimulator;

import java.util.HashMap;

public class GardenSimulator {
    public static void main(String[] args) {

        GardenSimulationAPI gardenAPI = new GardenSimulationAPI();

        gardenAPI.initializeGarden();
        HashMap<String, Object> initialPlantDetails = gardenAPI.getPlants();
        //applyPesticide, activateClimateControl, activateSprinklers (methods for manual controls)
        // day 1
        gardenAPI.rain(25);
        sleepOneHour();

        // day 2
        gardenAPI.temperature(60);
        gardenAPI.parasites("Aphids");
        sleepOneHour();

        // day 3
        gardenAPI.temperature(110);
        sleepOneHour();


        gardenAPI.getState();
        System.exit(0);
    }

    private static void sleepOneHour() {
        try {
            Thread.sleep(60 * 60 * 1000);
        } catch (InterruptedException e) {
            System.out.println("Sleep was interrupted");
        }
    }
}
