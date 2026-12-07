package com.gardensimulator.gardensimulator;

public abstract class GardenModule {
    private String name;

    public GardenModule(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public abstract void dailyCheck(Garden garden);

    protected void log(Garden garden, String event, String value, String details) {
        GardenLog.write(garden.getDay(), event, value, garden.countAlivePlants(),
                name + ": " + details);
    }
}
