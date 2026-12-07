package com.gardensimulator.gardensimulator;

public class ClimateSystem extends GardenModule {
    private static final int LOWEST_GOOD = 55;
    private static final int HIGHEST_GOOD = 75;

    public ClimateSystem() {
        super("Climate System");
    }

    private int temperatureAfterAdjusting(int before) {
        if (before < LOWEST_GOOD) {
            return LOWEST_GOOD;
        } else if (before > HIGHEST_GOOD) {
            return HIGHEST_GOOD;
        }
        return before;
    }

    @Override
    public void dailyCheck(Garden garden) {
        Weather weather = garden.getWeather();
        int before = weather.getTemperature();
        int after = temperatureAfterAdjusting(before);

        if (after > before) {
            weather.setTemperature(after);
            log(garden, "HEATING", "" + (after - before),
                    "Too cold (" + before + " F) - heater raised it to " + after + " F");
        } else if (after < before) {
            weather.setTemperature(after);
            log(garden, "COOLING", "" + (before - after),
                    "Too hot (" + before + " F) - cooler lowered it to " + after + " F");
        } else {
            log(garden, "CLIMATE", "" + before, "Temperature " + before + " F is fine - no action");
        }
    }
}
