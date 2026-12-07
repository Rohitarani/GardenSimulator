package com.gardensimulator.gardensimulator;

import java.util.ArrayList;

public class WateringSystem extends GardenModule {
    public WateringSystem() {
        super("Watering System");
    }

    @Override
    public void dailyCheck(Garden garden) {
        ArrayList<Plant> plants = garden.getPlants();
        int plantsWatered = 0;
        int totalWater = 0;

        for (int i = 0; i < plants.size(); i++) {
            Plant p = plants.get(i);
            if (!p.isAlive()) {
                continue;
            }
            int missing = p.getWaterRequirement() - p.getWaterLevel();
            if (missing > 0) {
                p.addWater(missing);
                plantsWatered++;
                totalWater = totalWater + missing;
            }
        }

        if (plantsWatered == 0) {
            log(garden, "WATERING", "0", "Moisture sensors OK - sprinklers not needed");
        } else {
            log(garden, "WATERING", "" + totalWater,
                    "Sprinklers gave " + totalWater + " water to " + plantsWatered + " dry plant(s)");
        }
    }
}
