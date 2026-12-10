package com.gardensimulator.gardensimulator;

import java.util.HashMap;

public class GardenSimulator {
    private static final long ONE_DAY = 10  * 1000;
    private static final int TOTAL_DAYS = 24;

    private static GardenSimulationAPI gardenAPI;

    public static void main(String[] args) {
        gardenAPI = new GardenSimulationAPI();

        // ---------- Day 1: start the garden ----------
        title(1, "initializeGarden, getPlants, getState");
        gardenAPI.initializeGarden();
        gardenAPI.startClock(ONE_DAY);
        HashMap<String, Object> plants = gardenAPI.getPlants();
        System.out.println("plants = " + plants.get("plants"));
        System.out.println("waterRequirement = " + plants.get("waterRequirement"));
        System.out.println("parasites = " + plants.get("parasites"));
        gardenAPI.getState();

        // ---------- Day 2: rain ----------
        waitForDay(2);
        title(2, "rain: normal, 1, 0, negative, smallest and largest numbers");
        gardenAPI.rain(10);
        gardenAPI.rain(1);
        gardenAPI.rain(0);
        gardenAPI.rain(-5);
        gardenAPI.rain(Integer.MIN_VALUE);
        gardenAPI.rain(Integer.MAX_VALUE);
        gardenAPI.rain(Integer.MAX_VALUE);
        gardenAPI.getState();

        // ---------- Day 3: safe and cold temperatures ----------
        waitForDay(3);
        title(3, "temperature: safe values, then cold values and below 40");
        gardenAPI.temperature(70);
        gardenAPI.temperature(55);
        gardenAPI.temperature(75);
        gardenAPI.temperature(54);
        gardenAPI.temperature(50);
        gardenAPI.temperature(40);
        gardenAPI.temperature(39);
        gardenAPI.temperature(0);
        gardenAPI.temperature(-20);
        gardenAPI.getState();

        // ---------- Day 4: warm temperatures ----------
        waitForDay(4);
        title(4, "temperature: each plant's upper limit");
        gardenAPI.temperature(76);
        gardenAPI.temperature(80);
        gardenAPI.temperature(81);
        gardenAPI.temperature(90);
        gardenAPI.temperature(91);
        gardenAPI.getState();

        // ---------- Day 5: hot temperatures ----------
        waitForDay(5);
        title(5, "temperature: hot values and above 120");
        gardenAPI.temperature(96);
        gardenAPI.temperature(101);
        gardenAPI.temperature(106);
        gardenAPI.temperature(111);
        gardenAPI.temperature(120);
        gardenAPI.temperature(500);
        gardenAPI.temperature(Integer.MAX_VALUE);
        gardenAPI.getState();

        // ---------- Day 6: climate control ----------
        waitForDay(6);
        title(6, "activateClimateControl: too cold, too hot, already fine");
        gardenAPI.temperature(40);
        gardenAPI.activateClimateControl();
        gardenAPI.temperature(120);
        gardenAPI.activateClimateControl();
        gardenAPI.activateClimateControl();
        gardenAPI.temperature(54);
        gardenAPI.activateClimateControl();
        gardenAPI.getState();

        // ---------- Day 7: every pest ----------
        waitForDay(7);
        title(7, "parasite: all six pests");
        gardenAPI.parasite("Aphids");
        gardenAPI.parasite("Whiteflies");
        gardenAPI.parasite("Spider Mites");
        gardenAPI.parasite("Hornworms");
        gardenAPI.parasite("Scale Insects");
        gardenAPI.parasite("Mealybugs");
        gardenAPI.getState();

        // ---------- Day 8: strange pest names ----------
        waitForDay(8);
        title(8, "parasite: lower/upper case, spaces, unknown, empty, null, alias");
        gardenAPI.applyPesticide();
        gardenAPI.parasite("aphids");
        gardenAPI.parasite("APHIDS");
        gardenAPI.parasite(" Aphids ");
        gardenAPI.parasite("Dragons");
        gardenAPI.parasite("123");
        gardenAPI.parasite("Aphids,x");
        gardenAPI.parasite("");
        gardenAPI.parasite("   ");
        gardenAPI.parasite(null);
        gardenAPI.parasites("Hornworms");
        gardenAPI.parasites(null);
        gardenAPI.getState();

        // ---------- Day 9: pest control ----------
        waitForDay(9);
        title(9, "parasite again and again, then applyPesticide twice");
        for (int i = 0; i < 6; i++) {
            gardenAPI.parasite("Aphids");
        }
        gardenAPI.applyPesticide();
        gardenAPI.applyPesticide();
        gardenAPI.parasite("Aphids");
        gardenAPI.getState();

        // ---------- Day 10: sprinklers ----------
        waitForDay(10);
        title(10, "activateSprinklers: dry plants, called twice, after rain");
        gardenAPI.activateSprinklers();
        gardenAPI.activateSprinklers();
        gardenAPI.rain(100);
        gardenAPI.activateSprinklers();

        // ---------- Day 11: addPlant ----------
        waitForDay(11);
        title(11, "addPlant: each kind, custom plant, null, unknown, same plant twice");
        gardenAPI.addPlant(ConfigReader.createPlant("Tomato"));
        gardenAPI.addPlant(ConfigReader.createPlant("Basil"));
        gardenAPI.addPlant(ConfigReader.createPlant("Pansy"));
        gardenAPI.addPlant(ConfigReader.createPlant("Cactus"));
        gardenAPI.addPlant(new Vegetable("Carrot", 5, 40, 90));
        gardenAPI.addPlant(null);
        gardenAPI.addPlant(ConfigReader.createPlant("Unicorn"));
        Plant samePlant = ConfigReader.createPlant("Kale");
        gardenAPI.addPlant(samePlant);
        gardenAPI.addPlant(samePlant);

        // ---------- Day 12: reports ----------
        waitForDay(12);
        title(12, "getPlants, getState and getStatus after adding plants");
        System.out.println("plants = " + gardenAPI.getPlants().get("plants"));
        gardenAPI.getState();
        gardenAPI.getStatus();

        // ---------- Day 13: random weather ----------
        waitForDay(13);
        title(13, "randomWeather five times");
        for (int i = 0; i < 5; i++) {
            gardenAPI.randomWeather();
        }
        gardenAPI.getState();

        // ---------- Day 14: bad clock values ----------
        waitForDay(14);
        title(14, "startClock(0) and startClock(-1000) must be ignored");
        gardenAPI.startClock(0);
        gardenAPI.startClock(-1000);

        // ---------- Day 15: quiet day ----------
        waitForDay(15);
        title(15, "quiet day - plants should heal tonight");

        // ---------- Day 16: heat wave ----------
        waitForDay(16);
        title(16, "heat wave: temperature(120) ten times - plants can die");
        for (int i = 0; i < 10; i++) {
            gardenAPI.temperature(120);
        }
        gardenAPI.getState();

        // ---------- Day 17: after deaths ----------
        waitForDay(17);
        title(17, "dead plants: getPlants, pests, rain and pesticide");
        System.out.println("plants still alive = " + gardenAPI.getPlants().get("plants"));
        gardenAPI.parasite("Aphids");
        gardenAPI.parasite("Mealybugs");
        gardenAPI.rain(5);
        gardenAPI.applyPesticide();
        gardenAPI.getState();

        // ---------- Day 18: replant ----------
        waitForDay(18);
        title(18, "replant after deaths");
        gardenAPI.addPlant(ConfigReader.createPlant("Tomato"));
        gardenAPI.addPlant(ConfigReader.createPlant("Lettuce"));
        gardenAPI.addPlant(ConfigReader.createPlant("Sunflower"));
        gardenAPI.getState();

        // ---------- Day 19: manual end of day ----------
        waitForDay(19);
        title(19, "endDay called by hand (skips to day 20)");
        gardenAPI.endDay();

        // ---------- Days 20 to 23: recovery ----------
        for (int day = 20; day <= 23; day++) {
            waitForDay(day);
            title(day, "recovery day - check health going up");
            gardenAPI.getState();
        }

        // ---------- Day 24: final report ----------
        waitForDay(TOTAL_DAYS);
        title(TOTAL_DAYS, "final report");
        System.out.println("plants = " + gardenAPI.getPlants().get("plants"));
        // wait for day 24 to end - its STATE line is the final report
        waitForDay(TOTAL_DAYS + 1);
        gardenAPI.stopClock();
        System.out.println("Plants alive after " + TOTAL_DAYS + " days: "
                + gardenAPI.getGarden().countAlivePlants());

        System.out.println("Test finished. Open log.txt to see every line.");
        System.exit(0);
    }

    // waits until the garden clock reaches the given day
    private static void waitForDay(int day) {
        while (gardenAPI.getGarden().getDay() < day) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                System.out.println("Sleep was interrupted");
            }
        }
    }

    private static void title(int day, String text) {
        System.out.println();
        System.out.println("===== Day " + day + ": " + text + " =====");
    }
}
