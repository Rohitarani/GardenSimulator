package com.gardensimulator.gardensimulator;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class ConfigReader {
    private static final String CONFIG_FILE = "garden-config.json";
    private static final int MINIMUM_PLANTS = 10;

    private static final String DEFAULT_CONFIG =
            "{ \"plants\": [ { \"name\": \"Kale\", \"amount\": 3 }, { \"name\": \"Basil\", \"amount\": 3 },"
          + " { \"name\": \"Okra\", \"amount\": 3 }, { \"name\": \"Pansy\", \"amount\": 3 },"
          + " { \"name\": \"Cactus\", \"amount\": 3 }, { \"name\": \"Tomato\", \"amount\": 3 },"
          + " { \"name\": \"Lettuce\", \"amount\": 3 }, { \"name\": \"Pepper\", \"amount\": 3 },"
          + " { \"name\": \"Rosemary\", \"amount\": 3 }, { \"name\": \"Sunflower\", \"amount\": 3 } ] }";

    public static void loadGarden(Garden garden) {
        String text = readFile(CONFIG_FILE);
        if (text == null) {
            GardenLog.write(garden.getDay(), "CONFIG", CONFIG_FILE, garden.countAlivePlants(),
                    "Config file not found or unreadable so the default plant list is used");
            text = DEFAULT_CONFIG;
        } else {
            GardenLog.write(garden.getDay(), "CONFIG", CONFIG_FILE, garden.countAlivePlants(),
                    "Reading plants from the config file");
        }

        addPlantsFromText(garden, text);

        if (garden.countAlivePlants() < MINIMUM_PLANTS) {
            GardenLog.write(garden.getDay(), "CONFIG", "too few plants", garden.countAlivePlants(),
                    "Fewer than " + MINIMUM_PLANTS + " plants so the default plant list is added too");
            addPlantsFromText(garden, DEFAULT_CONFIG);
        }
    }

    private static String readFile(String fileName) {
        try {
            BufferedReader br = new BufferedReader(new FileReader(fileName));
            String text = "";
            String line;
            while ((line = br.readLine()) != null) {
                text = text + line + "\n";
            }
            br.close();
            return text;
        } catch (IOException ioe) {
            return null;
        }
    }

    private static void addPlantsFromText(Garden garden, String text) {
        int position = text.indexOf("\"name\"");
        while (position != -1) {
            int entryEnd = text.indexOf('}', position);
            if (entryEnd == -1) {
                entryEnd = text.length();
            }
            try {
                int colon = text.indexOf(':', position);
                int firstQuote = text.indexOf('"', colon + 1);
                int secondQuote = text.indexOf('"', firstQuote + 1);
                String name = text.substring(firstQuote + 1, secondQuote).trim();

                int amountKey = text.indexOf("\"amount\"", secondQuote);
                if (amountKey == -1 || amountKey > entryEnd) {
                    throw new Exception("no amount for " + name);
                }
                int amountColon = text.indexOf(':', amountKey);
                int start = amountColon + 1;
                while (start < text.length() && text.charAt(start) == ' ') {
                    start++;
                }
                int end = start;
                while (end < text.length() && Character.isDigit(text.charAt(end))) {
                    end++;
                }
                if (end == start) {
                    throw new Exception("amount for " + name + " is not a whole number");
                }
                int amount = Integer.parseInt(text.substring(start, end));

                for (int i = 0; i < amount; i++) {
                    Plant plant = createPlant(name);
                    if (plant == null) {
                        GardenLog.write(garden.getDay(), "CONFIG", name, garden.countAlivePlants(),
                                "Unknown plant name was skipped");
                        break;
                    }
                    garden.addPlant(plant);
                }
            } catch (Exception e) {
                GardenLog.write(garden.getDay(), "CONFIG", "error", garden.countAlivePlants(),
                        "Bad plant entry was skipped: " + e.getMessage());
            }
            position = text.indexOf("\"name\"", entryEnd);
        }
    }

    public static Plant createPlant(String name) {
        Plant plant = null;
        if (name.equalsIgnoreCase("Kale")) {
            plant = new Vegetable("Kale", 10, 40, 80);
            plant.addParasite("Aphids");
            plant.addParasite("Whiteflies");
        } else if (name.equalsIgnoreCase("Basil")) {
            plant = new Herb("Basil", 6, 55, 95);
            plant.addParasite("Aphids");
            plant.addParasite("Spider Mites");
        } else if (name.equalsIgnoreCase("Okra")) {
            plant = new Vegetable("Okra", 12, 50, 110);
            plant.addParasite("Aphids");
            plant.addParasite("Hornworms");
        } else if (name.equalsIgnoreCase("Pansy")) {
            plant = new Flower("Pansy", 8, 40, 80);
            plant.addParasite("Aphids");
        } else if (name.equalsIgnoreCase("Cactus")) {
            plant = new Succulent("Cactus", 2, 40, 120);
            plant.addParasite("Scale Insects");
            plant.addParasite("Mealybugs");
        } else if (name.equalsIgnoreCase("Tomato")) {
            plant = new Vegetable("Tomato", 15, 50, 90);
            plant.addParasite("Hornworms");
            plant.addParasite("Whiteflies");
        } else if (name.equalsIgnoreCase("Lettuce")) {
            plant = new Vegetable("Lettuce", 9, 40, 75);
            plant.addParasite("Aphids");
        } else if (name.equalsIgnoreCase("Pepper")) {
            plant = new Vegetable("Pepper", 12, 55, 105);
            plant.addParasite("Spider Mites");
            plant.addParasite("Whiteflies");
        } else if (name.equalsIgnoreCase("Rosemary")) {
            plant = new Herb("Rosemary", 4, 40, 100);
            plant.addParasite("Scale Insects");
            plant.addParasite("Mealybugs");
        } else if (name.equalsIgnoreCase("Sunflower")) {
            plant = new Flower("Sunflower", 10, 50, 110);
            plant.addParasite("Aphids");
        }
        return plant;
    }
}
