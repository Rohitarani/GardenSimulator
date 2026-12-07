package com.gardensimulator.gardensimulator;

public class Vegetable extends Plant {
    public Vegetable(String species, int waterRequirement, int minTemp, int maxTemp) {
        super(species, waterRequirement, minTemp, maxTemp);
    }

    @Override
    public String getKind() {
        return "Vegetable";
    }

    @Override
    public int getDryDamage() {
        return 10;
    }

    @Override
    public int getHealAmount() {
        return 10;
    }
}
