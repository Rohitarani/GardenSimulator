package com.gardensimulator.gardensimulator;

import java.util.ArrayList;

public abstract class Plant {
    private static final int TEMPERATURE_DAMAGE = 10;
    private static final int PARASITE_DAMAGE = 8;
    private static final int MAX_WATER = 1000000;

    private int id;
    private String species;
    private int health;
    private int waterLevel;
    private int waterRequirement;
    private int minTemp;
    private int maxTemp;
    private ArrayList<String> parasites;
    private ArrayList<String> currentPests;
    private int daysInfested;
    private boolean alive;

    public Plant(String species, int waterRequirement, int minTemp, int maxTemp) {
        this.id = 0; // the garden gives the real id when the plant is added
        this.species = species;
        this.waterRequirement = waterRequirement;
        this.minTemp = minTemp;
        this.maxTemp = maxTemp;
        this.health = 100;
        this.waterLevel = waterRequirement;
        this.parasites = new ArrayList<String>();
        this.currentPests = new ArrayList<String>();
        this.daysInfested = 0;
        this.alive = true;
    }

    public abstract String getKind();

    public abstract int getDryDamage();

    public abstract int getHealAmount();

    public void addWater(int amount) {
        if (alive && amount > 0) {
            // stop at MAX_WATER so a huge number cannot overflow
            if (amount > MAX_WATER - waterLevel) {
                waterLevel = MAX_WATER;
            } else {
                waterLevel = waterLevel + amount;
            }
        }
    }

    // only classes in this package (the Garden) can set the id
    void setId(int id) {
        this.id = id;
    }

    public void addParasite(String parasiteName) {
        parasites.add(parasiteName);
    }

    public boolean isVulnerableTo(String parasiteName) {
        for (int i = 0; i < parasites.size(); i++) {
            if (parasites.get(i).equalsIgnoreCase(parasiteName)) {
                return true;
            }
        }
        return false;
    }

    public boolean infest(String parasiteName) {
        if (!alive || !isVulnerableTo(parasiteName) || hasPest(parasiteName)) {
            return false;
        }
        if (currentPests.isEmpty()) {
            daysInfested = 0;
        }
        for (int i = 0; i < parasites.size(); i++) {
            if (parasites.get(i).equalsIgnoreCase(parasiteName)) {
                currentPests.add(parasites.get(i));
            }
        }
        return true;
    }

    public boolean hasPest(String parasiteName) {
        for (int i = 0; i < currentPests.size(); i++) {
            if (currentPests.get(i).equalsIgnoreCase(parasiteName)) {
                return true;
            }
        }
        return false;
    }

    public boolean hasPests() {
        return !currentPests.isEmpty();
    }

    public String pestAttack(String parasiteName) {
        return loseHealth(PARASITE_DAMAGE, parasiteName + " attack");
    }

    public String temperatureShock(int temperature) {
        if (!alive || (temperature >= minTemp && temperature <= maxTemp)) {
            return null;
        }
        if (temperature > maxTemp) {
            return loseHealth(TEMPERATURE_DAMAGE, "too hot at " + temperature + " F");
        }
        return loseHealth(TEMPERATURE_DAMAGE, "too cold at " + temperature + " F");
    }

    private String loseHealth(int amount, String reason) {
        health = health - amount;
        if (health <= 0) {
            health = 0;
            alive = false;
            return reason + " - health reduced to 0 - DIED";
        }
        return reason + " - health reduced to " + health;
    }

    public void removePests() {
        currentPests.clear();
        daysInfested = 0;
    }

    public String endOfDay(int temperature) {
        if (!alive) {
            return "already dead";
        }
        int damage = 0;
        String problems = "";

        waterLevel = waterLevel - waterRequirement;
        if (waterLevel < 0) {
            waterLevel = 0;
            damage = damage + getDryDamage();
            problems = problems + "not enough water + ";
        }
        if (temperature < minTemp || temperature > maxTemp) {
            damage = damage + TEMPERATURE_DAMAGE;
            problems = problems + "bad temperature + ";
        }

        for (int i = 0; i < currentPests.size(); i++) {
            damage = damage + PARASITE_DAMAGE;
            problems = problems + currentPests.get(i) + " + ";
        }
        if (hasPests()) {
            daysInfested++;
        }

        if (problems.endsWith(" + ")) {
            problems = problems.substring(0, problems.length() - 3);
        }

        if (damage == 0) {
            if (health == 100) {
                return "no problems - health 100";
            }
            health = health + getHealAmount();
            if (health > 100) {
                health = 100;
            }
            return "healing - health increased to " + health;
        }

        health = health - damage;
        if (health <= 0) {
            health = 0;
            alive = false;
            return "DIED (" + problems + ")";
        }
        return problems + " - health reduced to " + health;
    }

    public int getId() { return id; }
    public String getSpecies() { return species; }
    public int getHealth() { return health; }
    public int getWaterLevel() { return waterLevel; }
    public int getWaterRequirement() { return waterRequirement; }
    public int getMinTemp() { return minTemp; }
    public int getMaxTemp() { return maxTemp; }

    public int getDaysInfested() { return daysInfested; }
    public boolean isAlive() { return alive; }

    public ArrayList<String> getParasites() {
        return new ArrayList<String>(parasites);
    }

    public ArrayList<String> getCurrentPests() {
        return new ArrayList<String>(currentPests);
    }

    public String describePests() {
        if (currentPests.isEmpty()) {
            return "none";
        }
        return String.join(" + ", currentPests);
    }
}
