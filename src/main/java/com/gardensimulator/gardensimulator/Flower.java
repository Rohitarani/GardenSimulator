package com.gardensimulator.gardensimulator;

public class Flower extends Plant {
    public Flower(String species, int waterRequirement, int minTemp, int maxTemp) {
        super(species, waterRequirement, minTemp, maxTemp);
    }

    @Override
    public String getKind() {
        return "Flower";
    }

    @Override
    public int getDryDamage() {
        return 12;
    }

    @Override
    public int getHealAmount() {
        return 8;
    }
}
