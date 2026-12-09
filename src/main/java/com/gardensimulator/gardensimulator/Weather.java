package com.gardensimulator.gardensimulator;

public class Weather {
    private static final int NORMAL_TEMPERATURE = 70;
    private static final int MIN_TEMPERATURE = 40;
    private static final int MAX_TEMPERATURE = 120;
    private static final int MAX_RAIN = 1000000;

    private int rainToday;
    private int temperature;
    private WeatherType type;

    public Weather() {
        resetForNewDay();
    }

    public void setType(WeatherType type) {
        this.type = type;
    }

    public void addRain(int amount) {
        if (amount > 0) {
            // stop at MAX_RAIN so a huge number cannot overflow
            if (amount > MAX_RAIN - rainToday) {
                rainToday = MAX_RAIN;
            } else {
                rainToday = rainToday + amount;
            }
        }
    }

    public int setTemperature(int newTemperature) {
        if (newTemperature < MIN_TEMPERATURE) {
            newTemperature = MIN_TEMPERATURE;
        } else if (newTemperature > MAX_TEMPERATURE) {
            newTemperature = MAX_TEMPERATURE;
        }
        temperature = newTemperature;
        return temperature;
    }

    public void resetForNewDay() {
        rainToday = 0;
        temperature = NORMAL_TEMPERATURE;
        type = WeatherType.SUNNY;
    }

    public int getRainToday() {
        return rainToday;
    }

    public int getTemperature() {
        return temperature;
    }

    public WeatherType getType() {
        return type;
    }
}
