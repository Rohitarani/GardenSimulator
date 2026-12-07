package com.gardensimulator.gardensimulator;

public enum WeatherType {
    SUNNY("Sunny", 75, 115, 0, 0),
    CLOUDY("Cloudy", 55, 85, 0, 0),
    RAINY("Rainy", 40, 65, 17, 25);

    private final String label;
    private final int lowestTemperature;
    private final int highestTemperature;
    private final int lowestRain;
    private final int highestRain;

    WeatherType(String label, int lowestTemperature, int highestTemperature,
                int lowestRain, int highestRain) {
        this.label = label;
        this.lowestTemperature = lowestTemperature;
        this.highestTemperature = highestTemperature;
        this.lowestRain = lowestRain;
        this.highestRain = highestRain;
    }

    public static WeatherType pickRandom() {
        double roll = Math.random();
        if (roll < 0.40) {
            return SUNNY;
        } else if (roll < 0.75) {
            return CLOUDY;
        }
        return RAINY;
    }

    public int randomTemperature() {
        return randomBetween(lowestTemperature, highestTemperature);
    }

    public int randomRainAmount() {
        return randomBetween(lowestRain, highestRain);
    }

    public String getLabel() {
        return label;
    }

    private static int randomBetween(int low, int high) {
        return low + (int) (Math.random() * (high - low + 1));
    }
}
