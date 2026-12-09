package com.gardensimulator.gardensimulator;

import java.util.ArrayList;

public class Garden {
    private static final int MAX_PLANTS_PER_ATTACK = 3;

    private ArrayList<Plant> plants;
    private ArrayList<GardenModule> modules;
    private WateringSystem wateringSystem;
    private ClimateSystem climateSystem;
    private PestControl pestControl;
    private Weather weather;
    private int day;
    private int nextPlantId;

    public Garden() {
        plants = new ArrayList<Plant>();
        weather = new Weather();
        wateringSystem = new WateringSystem();
        climateSystem = new ClimateSystem();
        pestControl = new PestControl();
        modules = new ArrayList<GardenModule>();
        modules.add(wateringSystem);
        modules.add(climateSystem);
        modules.add(pestControl);
        day = 1;
        nextPlantId = 1;
    }

    public void addPlant(Plant plant) throws Exception {
        if (plant == null) {
            throw new Exception("no plant was given");
        }
        if (plants.contains(plant)) {
            throw new Exception("this plant is already in the garden");
        }
        plant.setId(nextPlantId);
        nextPlantId++;
        plants.add(plant);
        GardenLog.write(day, "PLANT_ADDED", plant.getSpecies(), countAlivePlants(),
                "Planted #" + plant.getId() + " " + plant.getSpecies() + " (" + plant.getKind() + ")");
    }

    public void rain(int amount) {
        if (amount < 0) {
            GardenLog.write(day, "RAIN", "" + amount, countAlivePlants(),
                    "Ignored: rain cannot be negative");
            return;
        }
        weather.addRain(amount);
        for (int i = 0; i < plants.size(); i++) {
            plants.get(i).addWater(amount);
        }
        GardenLog.write(day, "RAIN", "" + amount, countAlivePlants(),
                "Rain added " + amount + " water to every living plant");
    }

    public void randomWeather() {
        WeatherType type = WeatherType.pickRandom();
        weather.setType(type);
        int temperature = weather.setTemperature(type.randomTemperature());
        GardenLog.write(day, "WEATHER", type.getLabel(), countAlivePlants(),
                "Today is " + type.getLabel() + " at " + temperature + " F");
        temperatureShock(temperature);
        if (type == WeatherType.RAINY) {
            rain(type.randomRainAmount());
        }
    }

    public void setTemperature(int temperature) {
        int used = weather.setTemperature(temperature);
        String details = "Temperature today is " + used + " F";
        if (used != temperature) {
            details = details + " (" + temperature + " F was out of range and was changed to " + used + " F)";
        }
        GardenLog.write(day, "TEMPERATURE", "" + temperature, countAlivePlants(), details);
        temperatureShock(used);
    }

    private void temperatureShock(int temperature) {
        for (int i = 0; i < plants.size(); i++) {
            Plant p = plants.get(i);
            String result = p.temperatureShock(temperature);
            if (result != null) {
                GardenLog.write(day, "HEALTH", "#" + p.getId() + " " + p.getSpecies(), countAlivePlants(), result);
            }
        }
    }

    public void parasite(String parasiteName) {
        if (parasiteName == null || parasiteName.trim().isEmpty()) {
            GardenLog.write(day, "PARASITE", "none", countAlivePlants(),
                    "Ignored: no parasite name was given");
            return;
        }
        parasiteName = parasiteName.trim();
        ArrayList<Plant> canAttack = new ArrayList<Plant>();
        for (int i = 0; i < plants.size(); i++) {
            Plant p = plants.get(i);
            if (p.isAlive() && p.isVulnerableTo(parasiteName) && !p.hasPest(parasiteName)) {
                canAttack.add(p);
            }
        }

        ArrayList<Plant> attacked = new ArrayList<Plant>();
        int howMany = 1 + (int) (Math.random() * MAX_PLANTS_PER_ATTACK);
        String infested = "";
        int count = 0;
        while (count < howMany && !canAttack.isEmpty()) {
            int pick = (int) (Math.random() * canAttack.size());
            Plant p = canAttack.remove(pick);
            p.infest(parasiteName);
            infested = infested + " #" + p.getId() + " " + p.getSpecies();
            count++;
            attacked.add(p);
        }

        if (count == 0) {
            GardenLog.write(day, "PARASITE", parasiteName, countAlivePlants(),
                    "No plant could be attacked by " + parasiteName
                            + " because no living plant is weak to it or they all have it already");
        } else {
            GardenLog.write(day, "PARASITE", parasiteName, countAlivePlants(),
                    parasiteName + " infested " + count + " plant(s):" + infested);
            for (int i = 0; i < attacked.size(); i++) {
                Plant p = attacked.get(i);
                GardenLog.write(day, "HEALTH", "#" + p.getId() + " " + p.getSpecies(), countAlivePlants(),
                        p.pestAttack(parasiteName));
            }
        }
    }

    public void endDay() {
        GardenLog.write(day, "DAY_END", weather.getTemperature() + " F", countAlivePlants(),
                "Day " + day + " is ending (rain today: " + weather.getRainToday() + ")");

        for (int i = 0; i < modules.size(); i++) {
            GardenModule module = modules.get(i);
            try {
                module.dailyCheck(this);
            } catch (Exception e) {
                GardenLog.write(day, "ERROR", module.getName(), countAlivePlants(),
                        "Module failed today: " + e.getMessage());
            }
        }

        for (int i = 0; i < plants.size(); i++) {
            Plant p = plants.get(i);
            if (!p.isAlive()) {
                continue;
            }
            try {
                String result = p.endOfDay(weather.getTemperature());
                GardenLog.write(day, "PLANT_STATUS", "#" + p.getId() + " " + p.getSpecies(),
                        countAlivePlants(), result);
            } catch (Exception e) {
                GardenLog.write(day, "ERROR", "#" + p.getId(), countAlivePlants(),
                        "Problem updating this plant: " + e.getMessage());
            }
        }

        // status of every plant at the end of this day, before the next day starts
        logState();

        weather.resetForNewDay();
        day++;
        GardenLog.write(day, "DAY_START", "" + weather.getTemperature(), countAlivePlants(),
                "Day " + day + " begins. Weather reset to normal.");
    }

    public void logState() {
        String alive = "";
        String dead = "";
        for (int i = 0; i < plants.size(); i++) {
            Plant p = plants.get(i);
            String name = "#" + p.getId() + " " + p.getSpecies();
            if (p.isAlive()) {
                alive = alive + " " + name + "(health " + p.getHealth() + ")";
            } else {
                dead = dead + " " + name;
            }
        }
        if (dead.isEmpty()) {
            dead = " none";
        }
        GardenLog.write(day, "STATE", "alive=" + countAlivePlants(), countAlivePlants(),
                "Alive:" + alive + " | Dead:" + dead);
    }

    public int countAlivePlants() {
        int count = 0;
        for (int i = 0; i < plants.size(); i++) {
            if (plants.get(i).isAlive()) {
                count++;
            }
        }
        return count;
    }

    public ArrayList<Plant> getPlants() {
        return new ArrayList<Plant>(plants);
    }

    public Weather getWeather() {
        return weather;
    }

    public int getDay() {
        return day;
    }

    public void activateSprinklers() {
        wateringSystem.dailyCheck(this);
    }

    public void activateClimateControl() {
        climateSystem.dailyCheck(this);
    }

    public void applyPesticide() {
        pestControl.sprayAll(this);
    }
}
