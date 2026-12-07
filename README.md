GARDEN SIMULATOR - USER MANUAL AND TESTING GUIDE
================================================

This file explains how the Garden Simulator works.

1. WHAT THE PROGRAM DOES
------------------------
The program simulates an automated garden. Plants lose health when bad
things happen (pests, bad temperature, not enough water). Three automatic
systems look after them: sprinklers, climate control and pest control.
When a day ends without problems, plants heal.

Health: every plant starts at 100. It can never go above 100.
        A plant dies when its health reaches 0. A dead plant stays dead.
Log:    every event is written to log.txt


2. THE PLANTS
-------------
The garden is filled from garden-config.json when initializeGarden() runs.
If the file is missing or lists fewer than 10 plants, a default list is
used (3 of each plant, 30 plants in total).

Plant      Type       Water needed  Safe temperature  Can be attacked by
                      per day       (F)
---------  ---------  ------------  ----------------  ---------------------------
Kale       Vegetable  10            40 - 80           Aphids, Whiteflies
Basil      Herb        6            55 - 95           Aphids, Spider Mites
Okra       Vegetable  12            50 - 110          Aphids, Hornworms
Pansy      Flower      8            40 - 80           Aphids
Cactus     Succulent   2            40 - 120          Scale Insects, Mealybugs
Tomato     Vegetable  15            50 - 90           Hornworms, Whiteflies
Lettuce    Vegetable   9            40 - 75           Aphids
Pepper     Vegetable  12            55 - 105          Spider Mites, Whiteflies
Rosemary   Herb        4            40 - 100          Scale Insects, Mealybugs
Sunflower  Flower     10            50 - 110          Aphids

Every plant is safe between 55 F and 75 F.

Each plant type behaves differently:

Type       Damage when dry   Healing after a good day
---------  ----------------  ------------------------
Vegetable  10                +10
Herb        8                + 8
Flower     12                + 8
Succulent   2                + 4


3. THE PESTS
------------
Pest           Plants it attacks
-------------  ---------------------------------------------
Aphids         Kale, Basil, Okra, Pansy, Lettuce, Sunflower
Whiteflies     Kale, Tomato, Pepper
Spider Mites   Basil, Pepper
Hornworms      Okra, Tomato
Scale Insects  Cactus, Rosemary
Mealybugs      Cactus, Rosemary

When parasites("<name>") is called:
- 1 to 3 living plants that are weak to that pest are picked at random.
  A plant that already has that pest is not picked again.
- Each picked plant loses 8 health right away.


4. TEMPERATURE AND WEATHER
--------------------------
temperature(degrees):
- Any value below 40 becomes 40, and any value above 120 becomes 120.
  The log says when this happens.
- Every living plant outside its safe range loses 10 health right away.
- Each call counts separately: two bad temperatures in one day means
  two hits of 10.
- At the start of each new day the temperature goes back to 70 F.

Weather in the screen app (it is random each day):
Weather  Chance  Temperature (F)  Rain
-------  ------  ---------------  --------
Sunny    40%     75 - 115         none
Cloudy   35%     55 - 85          none
Rainy    25%     40 - 65          17 - 25


5. RAIN AND WATER
-----------------
rain(amount):
- Every living plant gets that much water.
- Rain does not change health.
- Negative rain is ignored, and the log says so. rain(0) is allowed.
- Every plant uses its "water needed per day" at the end of each day.


6. THE AUTOMATIC SYSTEMS (they run at the end of every day)
------------------------------------------------------------
They run in this order, before the plants are checked:

1) Sprinklers (Watering System)
   Any plant with less water than it needs gets topped up to exactly
   what it needs. If no plant is dry, the log says "sprinklers not
   needed".

2) Climate control (Climate System)
   Below 55 F: the heater raises it to 55 F.
   Above 75 F: the cooler lowers it to 75 F.
   Between 55 and 75 F: no action.

3) Pest control
   Every plant that has pests is sprayed the same day, and the pests
   are removed. Spraying does not give back health.

The same three systems can also be started by hand at any time:
   activateSprinklers(), activateClimateControl(), applyPesticide()
applyPesticide() removes pests from every plant right away. It does not
change health.


7. WHAT HAPPENS AT THE END OF A DAY
-----------------------------------
1) The DAY_END line is written.
2) The three systems run (section 6).
3) Each living plant is checked:
   - It uses its daily water. If there is not enough, it loses its
     "damage when dry" amount (section 2).
   - If the temperature is still outside its safe range, it loses 10.
   - For each pest still on it, it loses 8.
   - If nothing is wrong, it heals by its healing amount (section 2),
     up to 100.
   Because the systems run first, a plant normally has no problems at
   this point, so it heals.
4) The temperature goes back to 70 F and the next day starts.


9. API METHODS
-------------------------------------------
initializeGarden()      Creates the garden from garden-config.json, starts
                        a new log.txt and starts the clock (1 hour = 1 day).
getPlants()             Returns a HashMap with:
                          "plants"           names of living plant types
                          "waterRequirement" water each one needs per day
                          "parasites"        pests each one is weak to
                        Dead plant types are left out.
rain(int amount)        See section 5.
temperature(int degrees)  See section 4.
parasite(String name)   See section 3.  parasites(name) also works.
getState()              Logs which plants are alive (with health) and
                        which are dead.  getStatus() also works.


10. HOW TO RUN
--------------
Screen app (JavaFX):
  Run GardenApp (or Launcher) in IntelliJ.
  - Pick a plant on the left, then click an empty square to plant it.
  - Click a living plant to see its health, water, safe temperature and
    pests.
  - Click a dead plant's square to plant a new one there.
  - Press "Start garden" to start and "Pause" to stop.
  - "End & save" writes the final state to log.txt and closes the app.
  - In the screen app one day is short (SCREEN_DAY_MILLIS in
    GardenController). Each day gets random weather, and each pest has a
    15% chance to attack.
  - The 6 x 8 grid holds up to 48 plants.

API test (no screen):
  Run GardenSimulator.
  initializeGarden(), getPlants(), then one or more calls each day,
  sleepOneHour() between days, and getState() at the end.


11. HOW TO READ log.txt
-----------------------
Every line has the same 5 columns, separated by commas:

   DAY, EVENT, EVENT_VALUE, PLANTS_ALIVE, DETAILS

DAY           garden day number
EVENT         what happened (list below)
EVENT_VALUE   the main value of the event (amount, degrees, name)
PLANTS_ALIVE  how many plants are alive at that moment
DETAILS       a plain-English explanation (it never contains commas)

Events:
CONFIG        reading garden-config.json
PLANT_ADDED   a plant was planted
INITIALIZE    the garden started (day 1 begins)
GET_PLANTS    getPlants() was called
RAIN          rain() was called
TEMPERATURE   temperature() was called
PARASITE      parasite() was called
HEALTH        a plant lost health right away
              e.g. "too hot at 120 F - health reduced to 90"
              e.g. "Aphids attack - health reduced to 92"
              e.g. "Hornworms attack - health reduced to 0 - DIED"
DAY_END       the day is ending (value = temperature)
WATERING      sprinklers check (value = total water given)
HEATING       heater raised the temperature (value = degrees raised)
COOLING       cooler lowered the temperature (value = degrees lowered)
CLIMATE       temperature was fine, no action
PEST_CONTROL  automatic spraying (value = plants sprayed)
PESTICIDE     pesticide applied by hand (value = plants cleaned)
PLANT_STATUS  end-of-day result for each plant
              e.g. "healing - health increased to 98"
              e.g. "no problems - health 100"
              e.g. "DIED (not enough water)"
DAY_START     a new day begins
STATE         getState(): every plant with its health, and the dead ones
ERROR         something went wrong, but the program kept going
