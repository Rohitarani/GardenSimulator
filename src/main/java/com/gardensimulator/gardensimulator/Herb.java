package com.gardensimulator.gardensimulator;

public class Herb extends Plant {
    public Herb(String species, int waterRequirement, int minTemp, int maxTemp) {
        super(species, waterRequirement, minTemp, maxTemp);
    }

    @Override
    public String getKind() {
        return "Herb";
    }

    @Override
    public int getDryDamage() {
        return 8;
    }

    @Override
    public int getHealAmount() {
        return 8;
    }
}
