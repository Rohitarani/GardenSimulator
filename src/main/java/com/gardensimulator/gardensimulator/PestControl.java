package com.gardensimulator.gardensimulator;

import java.util.ArrayList;

public class PestControl extends GardenModule {
    public PestControl() {
        super("Pest Control");
    }

    @Override
    public void dailyCheck(Garden garden) {
        ArrayList<Plant> plants = garden.getPlants();
        String sprayed = "";
        int count = 0;

        for (int i = 0; i < plants.size(); i++) {
            Plant p = plants.get(i);
            if (p.isAlive() && p.hasPests()) {
                sprayed = sprayed + " #" + p.getId() + " " + p.getSpecies()
                        + " (" + p.describePests() + ")";
                p.removePests();
                count++;
            }
        }

        if (count == 0) {
            log(garden, "PEST_CONTROL", "0", "Pest sensors found nothing to spray");
        } else {
            log(garden, "PEST_CONTROL", "" + count, "Sprayed pesticide on:" + sprayed);
        }
    }

    public void sprayAll(Garden garden) {
        ArrayList<Plant> plants = garden.getPlants();
        int count = 0;
        for (int i = 0; i < plants.size(); i++) {
            Plant p = plants.get(i);
            if (p.isAlive() && p.hasPests()) {
                p.removePests();
                count++;
            }
        }
        log(garden, "PESTICIDE", "" + count, "Pesticide applied by the user, removed pests from " + count + " plant(s)");
    }
}
