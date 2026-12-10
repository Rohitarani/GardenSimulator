# Garden Simulator

Garden Simulator is a JavaFX app for planting a garden and watching it respond to weather, temperature and pests. At the end of each garden day, three automatic systems look after the plants: sprinklers water dry plants, climate control moves the temperature toward a safe range, and pest control sprays infested plants. You can also drive the garden through its Java API without opening the app.

Every event is written to `log.txt` and printed to the console.

## Contents

- [Requirements](#requirements)
- [Quick start](#quick-start)
- [Weather](#weather)
- [Plants](#plants)
- [Health](#health)
- [Weather, temperature and pests](#weather-temperature-and-pests)
- [What happens at the end of a day](#what-happens-at-the-end-of-a-day)
- [API reference](#api-reference)
- [The event log](#the-event-log)

## Requirements

- JDK 21
- Maven (the included Maven wrapper `mvnw` downloads it for you)
- JavaFX 21.0.6 (pulled in by Maven)

## Quick start

| To run | In IntelliJ IDEA | How time works |
| --- | --- | --- |
| The app | Open the folder as a Maven project, select JDK 21, and run `Launcher.main()`. | One garden day passes every 5 seconds while the garden is running. |
| The API test | Run `GardenSimulator.main()`. | Sends 24 scripted events, one every 10 seconds. |

## Weather
At the start of every garden day the app picks the weather and may send pests:

| Weather | Chance | Temperature (°F) | Rain per living plant |
| --- | ---: | --- | ---: |
| Sunny | 40% | 75–115 | 0 |
| Cloudy | 35% | 55–85 | 0 |
| Rainy | 25% | 40–65 | 17–25 |

Each of the six pest types also has its own 15% chance to arrive, so several kinds can appear on the same day.

The app starts with an empty garden and a fresh `log.txt`. Copy any log you want to keep before you open the app again.

## Plants

| Plant | Type | Water per day | Safe temperature (°F) | Pests |
| --- | --- | ---: | --- | --- |
| Kale | Vegetable | 10 | 40–80 | Aphids, Whiteflies |
| Basil | Herb | 6 | 55–95 | Aphids, Spider Mites |
| Okra | Vegetable | 12 | 50–110 | Aphids, Hornworms |
| Pansy | Flower | 8 | 40–80 | Aphids |
| Cactus | Succulent | 2 | 40–120 | Scale Insects, Mealybugs |
| Tomato | Vegetable | 15 | 50–90 | Hornworms, Whiteflies |
| Lettuce | Vegetable | 9 | 40–75 | Aphids |
| Pepper | Vegetable | 12 | 55–105 | Spider Mites, Whiteflies |
| Rosemary | Herb | 4 | 40–100 | Scale Insects, Mealybugs |
| Sunflower | Flower | 10 | 50–110 | Aphids |

Every plant is safe between 55°F and 75°F.

## Health

Every plant starts with **100 health**. Health carries over from day to day and never goes above 100. A plant whose health reaches 0 dies and stays dead.

Health changes only during the end-of-day check:

| Problem at the check | Health lost |
| --- | ---: |
| Not enough water | Depends on the type, see below |
| Temperature outside the plant's safe range | 10 |
| Each pest on the plant | 8 |

If the check finds no problem, the plant heals.

| Type | Health lost when short of water | Health gained after a day with no problems |
| --- | ---: | ---: |
| Vegetable | 10 | 5 |
| Herb | 8 | 4 |
| Flower | 12 | 4 |
| Succulent | 2 | 2 |

## Weather, temperature and pests

- **Rain.** `rain(amount)` adds that much water to every living plant right away. Zero is allowed. A negative amount is ignored and logged.
- **Temperature.** `temperature(degrees)` sets today's temperature. Values below 40°F become 40°F, and values above 120°F become 120°F. Health doesn't change right away. The temperature is checked at the end of the day, after climate control has adjusted it.
- **Pests.** `parasite(name)` sends a pest to 1–3 random living plants that are weak to it and don't already have it. If any plant qualifies, at least one is attacked. Names ignore upper and lower case. An empty or missing name is ignored and logged, and so is a pest that no living plant is weak to. Health doesn't change right away. Each pest costs 8 health at the end of the day.

## What happens at the end of a day

| Step | What happens |
| ---: | --- |
| 1 | The garden logs `DAY_END` with the temperature and the day's total rain. |
| 2 | **Sprinklers** give each living plant exactly the water it still needs for the day. |
| 3 | **Climate control** raises a temperature below 50°F, or lowers one above 85°F, by up to 15°F. For example, 40°F becomes 50°F, and 120°F becomes 105°F. |
| 4 | **Pest control** sprays plants that have been infested since an earlier day. A plant whose first pests arrived today keeps them until the next day's spray. |
| 5 | **Each living plant is checked.** It uses its daily water, then loses health for each problem in the [Health](#health) table. A plant with no problems heals. |
| 6 | The next day starts. The temperature goes back to 70°F, the weather to Sunny and the rain total to 0, and the garden logs `DAY_START`. |

Because the sprinklers run before the check, plants don't go short of water while the system works normally. In practice, health is lost to temperatures that climate control can't fully correct, and to pests on their first day.

**Example.** A healthy basil plant (safe range 55–95°F) is exposed to 120°F. Nothing changes right away. At the end of the day climate control lowers the temperature to 105°F. That is still too hot for basil, so it drops to **90**. The next day stays at 70°F with no problems, so basil heals by 4 to **94**.

## API reference

Create the API with `new GardenSimulationAPI()`. If you call a method before `initializeGarden()`, the API initializes the garden first. The exceptions are `startClock()` and `stopClock()`.

| Method | What it does |
| --- | --- |
| `initializeGarden()` | Creates a fresh `log.txt` and loads the plants from `garden-config.json`. It then starts day 1 and a clock that ends one garden day every real hour. |
| `getPlants()` | Returns a `HashMap` with three lists that line up by index. `plants` holds the species names, `waterRequirement` the daily water need and `parasites` the pests for that species. Each living species appears once. |
| `rain(int amount)` | Adds water to every living plant. |
| `temperature(int degrees)` | Sets today's temperature in °F. |
| `parasite(String name)` | Sends a pest. `parasites(name)` does the same thing. |
| `randomWeather()` | Picks today's weather the same way the app does. |
| `addPlant(Plant plant)` | Adds one plant to the garden. |
| `activateSprinklers()` | Runs the sprinklers now. |
| `activateClimateControl()` | Runs climate control now. |
| `applyPesticide()` | Removes all pests from every living plant now. |
| `getState()` | Logs a `STATE` line listing every living plant with its health and every dead plant. `getStatus()` does the same thing. |
| `endDay()` | Runs the end-of-day steps now and moves to the next day. |
| `startClock(long dayLengthMillis)` | Restarts the clock so that one garden day lasts `dayLengthMillis`. Use a value greater than 0. |
| `stopClock()` | Stops automatic day changes. |

## The event log

`log.txt` starts with a header row, and every row has five comma-separated columns:

```text
DAY, EVENT, EVENT_VALUE, PLANTS_ALIVE, DETAILS
1, CONFIG, garden-config.json, 0, Reading plants from the config file
1, PLANT_ADDED, Kale, 1, Planted #1 Kale (Vegetable)
```

`DAY` is the garden day and `EVENT` names what happened. `EVENT_VALUE` is the main value, `PLANTS_ALIVE` is the live count at that moment and `DETAILS` explains the result. A comma inside a value is written as ` -` so each row keeps five columns.

| Event | Meaning |
| --- | --- |
| `CONFIG`, `PLANT_ADDED`, `INITIALIZE` | Loading the config, each plant added with its number, and the starting count. |
| `GET_PLANTS` | The living species returned by `getPlants()`. |
| `STATE` | A snapshot of every living plant with its health, and every dead plant. |
| `WEATHER` | The weather picked for the day. |
| `RAIN`, `TEMPERATURE`, `PARASITE` | An input applied to the garden, or why it was ignored. |
| `DAY_END`, `DAY_START` | The end of one garden day and the start of the next. |
| `WATERING` | Water given by the sprinklers. 0 means no plant needed any. |
| `HEATING`, `COOLING`, `CLIMATE` | Degrees of heating or cooling, or a temperature that needed no change. |
| `PEST_CONTROL`, `PESTICIDE` | Plants sprayed automatically at day end, or by the **Pest Control** tile or `applyPesticide()`. |
| `PLANT_STATUS` | Each living plant's result at day end: healed, lost health (with the reasons) or `DIED`. |
| `ERROR` | A problem caught while handling a call. The garden keeps running. |
