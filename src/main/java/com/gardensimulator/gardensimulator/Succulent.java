package com.gardensimulator.gardensimulator;

public class Succulent extends Plant {
    public Succulent(String species, int waterRequirement, int minTemp, int maxTemp) {
        super(species, waterRequirement, minTemp, maxTemp);
    }

    @Override
    public String getKind() {
        return "Succulent";
    }

    @Override
    public int getDryDamage() {
        return 2;
    }

    @Override
    public int getHealAmount() {
        return 4;
    }
}
