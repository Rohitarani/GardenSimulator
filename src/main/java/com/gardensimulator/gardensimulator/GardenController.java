package com.gardensimulator.gardensimulator;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;

public class GardenController {
    private static final int ROWS = 6;
    private static final int COLUMNS = 8;
    private static final String[] PLANT_NAMES = {"Kale", "Basil", "Okra", "Pansy", "Cactus",
                                                 "Tomato", "Lettuce", "Pepper", "Rosemary", "Sunflower"};
    private static final String[] PESTS = {"Aphids", "Hornworms", "Scale Insects",
                                           "Whiteflies", "Spider Mites", "Mealybugs"};
    private static final String[] PEST_IMAGES = {"aphid.png", "hornworm.png", "scaleinsect.png",
                                                 "whiteflies.png", "spider.png", "mealybug.png"};
    private static final int PLANT_PICTURE_SIZE = 56;
    private static final int PEST_PICTURE_SIZE = 24;
    private static final int WEATHER_PICTURE_SIZE = 96;
    private static final int CHOICE_PICTURE_SIZE = 32;
    private static final String START_TEXT = "\u25B6  Start garden";
    private static final String PAUSE_TEXT = "\u275A\u275A  Pause";
    private static final long SCREEN_DAY_MILLIS = 10 * 1000;
    private static final double PEST_CHANCE = 0.15;
    @FXML private Label statusLabel;
    @FXML private Label dayLabel;
    @FXML private ImageView weatherImage;
    @FXML private Label weatherNameLabel;
    @FXML private Label weatherTempLabel;
    @FXML private Button simulateButton;
    @FXML private GridPane plantChoiceBox;
    @FXML private GridPane gardenGrid;
    @FXML private TextArea logArea;
    @FXML private VBox messageBox;
    @FXML private Label messageText;

    private GardenSimulationAPI api;
    private ToggleGroup plantChoices;
    private Plant[][] cells = new Plant[ROWS][COLUMNS];
    private Button[][] squares = new Button[ROWS][COLUMNS];
    private boolean simulating = false;
    private String plantedLine = "";
    private int lastDaySeen = 0;
    private HashMap<String, Image> pictures = new HashMap<>();
    private String safeRanges = "";
    private Stage helpWindow;

    @FXML
    public void initialize() {
        plantChoices = new ToggleGroup();
        for (int i = 0; i < PLANT_NAMES.length; i++) {
            Plant sample = ConfigReader.createPlant(PLANT_NAMES[i]);
            safeRanges = safeRanges + "   " + PLANT_NAMES[i] + ": " + sample.getMinTemp()
                    + "-" + sample.getMaxTemp() + " F\n";
            RadioButton choice = new RadioButton(PLANT_NAMES[i]);
            choice.setUserData(PLANT_NAMES[i]);
            choice.setGraphic(makePicture(PLANT_NAMES[i].toLowerCase() + ".png", CHOICE_PICTURE_SIZE));
            choice.setToggleGroup(plantChoices);
            if (i == 0) {
                choice.setSelected(true);
            }
            plantChoiceBox.add(choice, i % 2, i / 2);
        }

        api = new GardenSimulationAPI();
        api.startEmptyGarden();
        simulateButton.setText(START_TEXT);

        buildGrid();

        Timeline refresher = new Timeline(new KeyFrame(Duration.seconds(1), new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                refreshScreen();
            }
        }));
        refresher.setCycleCount(Timeline.INDEFINITE);
        refresher.play();
        refreshScreen();
    }

    private void buildGrid() {
        for (int c = 0; c < COLUMNS; c++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(100.0 / COLUMNS);
            gardenGrid.getColumnConstraints().add(column);
        }
        for (int r = 0; r < ROWS; r++) {
            RowConstraints row = new RowConstraints();
            row.setPercentHeight(100.0 / ROWS);
            gardenGrid.getRowConstraints().add(row);
        }
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLUMNS; c++) {
                Button square = new Button();
                square.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
                square.setContentDisplay(ContentDisplay.TOP);
                square.getStyleClass().add("soil-square");
                final int row = r;
                final int column = c;
                square.setOnAction(new EventHandler<ActionEvent>() {
                    @Override
                    public void handle(ActionEvent event) {
                        onSquareClick(row, column);
                    }
                });
                squares[r][c] = square;
                gardenGrid.add(square, c, r);
            }
        }
    }

    private void onSquareClick(int row, int column) {
        Plant current = cells[row][column];
        if (current != null && current.isAlive()) {
            showInfo(current.getSpecies() + " #" + current.getId() + " (" + current.getKind() + ")\n"
                    + "Health: " + current.getHealth() + "\n"
                    + "Water: " + current.getWaterLevel() + " (needs " + current.getWaterRequirement() + " a day)\n"
                    + "Safe temperature: " + current.getMinTemp() + " to " + current.getMaxTemp() + " F\n"
                    + "Can be attacked by: " + String.join(", ", current.getParasites()) + "\n"
                    + "Pests now: " + current.describePests());
            return;
        }
        RadioButton selected = (RadioButton) plantChoices.getSelectedToggle();
        Plant plant = ConfigReader.createPlant((String) selected.getUserData());
        if (plant != null) {
            api.addPlant(plant);
            cells[row][column] = plant;
        }
        refreshScreen();
    }

    @FXML
    protected void onSimulateClick() {
        if (!simulating) {
            if (api.getGarden().countAlivePlants() == 0) {
                showInfo("Please plant something first: choose a plant and click a square.");
                return;
            }
            if (plantedLine.equals("")) {
                plantedLine = describePlanting();
            }
            api.startClock(SCREEN_DAY_MILLIS);
            simulating = true;
            simulateButton.setText(PAUSE_TEXT);
        } else {
            api.stopClock();
            simulating = false;
            simulateButton.setText(START_TEXT);
        }
    }

    @FXML
    protected void onSprinklerClick() {
        api.activateSprinklers();
        refreshScreen();
    }

    @FXML
    protected void onClimateClick() {
        api.activateClimateControl();
        refreshScreen();
    }

    @FXML
    protected void onPesticideClick() {
        api.applyPesticide();
        refreshScreen();
    }

    @FXML
    protected void onFinishClick() {
        api.stopClock();
        api.getState();
        Platform.exit();
        System.exit(0);
    }

    @FXML
    protected void onHelpClick() {
        if (helpWindow == null) {
            helpWindow = buildHelpWindow();
        }
        helpWindow.show();
        helpWindow.toFront();
    }

    private Stage buildHelpWindow() {
        VBox page = new VBox(10);
        page.setPadding(new Insets(18, 22, 22, 22));

        Label title = new Label("How to use the Garden Simulator");
        title.getStyleClass().add("app-title");
        page.getChildren().add(title);
        page.getChildren().add(helpText("Plant a garden, start the clock and watch your plants respond to "
                + "weather, temperature and pests. At the end of every garden day the sprinklers, climate "
                + "control and pest control look after the plants by themselves."));

        page.getChildren().add(helpHeading("Getting started"));
        page.getChildren().add(helpText("1. Choose a plant under Select Plant, then click an empty square. "
                + "The grid has " + ROWS + " rows and " + COLUMNS + " columns, so it holds up to "
                + (ROWS * COLUMNS) + " plants.\n"
                + "2. Press Start garden. One garden day passes every " + (SCREEN_DAY_MILLIS / 1000)
                + " seconds. You must plant at least one plant first.\n"
                + "3. Watch the weather card, the plants and the Garden Diary. Use the Garden Controls "
                + "whenever you like.\n"
                + "4. Press End & save when you are done."));

        page.getChildren().add(helpHeading("Top bar"));
        page.getChildren().add(helpTable(new String[][] {
                {"Start garden", "Starts the clock. The button then changes to Pause."},
                {"Pause", "Stops the clock. Press Start garden to continue."},
                {"Help", "Opens this window."},
                {"End & save", "Writes the final state of every plant to log.txt and closes the program."}
        }, false));

        page.getChildren().add(helpHeading("Left panel"));
        page.getChildren().add(helpTable(new String[][] {
                {"Weather card", "The day number, today's weather and picture, the temperature in \u00B0F "
                        + "and how many plants are alive."},
                {"Select Plant", "The ten plant varieties. Pick one, then click a square in the garden."},
                {"Sprinkler System", "Tops up every dry plant to its daily water need, right now."},
                {"Climate Control", "Right now, raises a temperature below 50 \u00B0F or lowers one above "
                        + "85 \u00B0F, by up to 15 \u00B0F."},
                {"Pest Control", "Removes all pests from every living plant, right now."},
                {"Garden Diary", "A short summary of each day, newest first. Every detail is in log.txt."}
        }, false));

        page.getChildren().add(helpHeading("The garden"));
        page.getChildren().add(helpText("- Click an empty square to plant the chosen variety.\n"
                + "- Click a living plant to see its number, type, health, current water, daily water need, "
                + "safe temperature range, the pests that can attack it and the pests it has now.\n"
                + "- Click a dead plant's square to plant a new one there.\n"
                + "- The bar under each plant is its health: green 75-100, light green 50-74, "
                + "yellow 25-49, red below 25.\n"
                + "- Small bug pictures in the top-right corner of a square mean the plant has pests.\n"
                + "- A faded picture means the plant is dead.\n"
                + "- Opening the program starts an empty garden and a new log.txt, so copy any log you "
                + "want to keep first."));

        page.getChildren().add(helpHeading("Each new day"));
        page.getChildren().add(helpText("While the garden runs, every new day gets random weather:"));
        page.getChildren().add(helpTable(new String[][] {
                {"Weather", "Chance, temperature and rain"},
                {"Sunny", "40% of days, 75-115 \u00B0F, no rain"},
                {"Cloudy", "35% of days, 55-85 \u00B0F, no rain"},
                {"Rainy", "25% of days, 40-65 \u00B0F, 17-25 water for every living plant"}
        }, true));
        page.getChildren().add(helpText("Each of the six pests also has its own "
                + Math.round(PEST_CHANCE * 100) + "% chance to arrive, so several kinds can come on the "
                + "same day. A pest attacks 1 to 3 plants that are weak to it."));

        page.getChildren().add(helpHeading("The plants"));
        String[][] plantRows = new String[PLANT_NAMES.length + 1][];
        plantRows[0] = new String[] {"Plant", "Type", "Water a day", "Safe temperature", "Pests"};
        for (int i = 0; i < PLANT_NAMES.length; i++) {
            Plant sample = ConfigReader.createPlant(PLANT_NAMES[i]);
            plantRows[i + 1] = new String[] {sample.getSpecies(), sample.getKind(),
                    "" + sample.getWaterRequirement(),
                    sample.getMinTemp() + "-" + sample.getMaxTemp() + " \u00B0F",
                    String.join(", ", sample.getParasites())};
        }
        page.getChildren().add(helpTable(plantRows, true));
        page.getChildren().add(helpText("Every plant is safe between 55 \u00B0F and 75 \u00B0F."));

        page.getChildren().add(helpHeading("Health"));
        page.getChildren().add(helpText("Every plant starts with 100 health and can never go above 100. "
                + "Health only changes at the end of the day. A plant loses 10 health if the temperature "
                + "is outside its safe range, 8 for each pest on it, and more if it is short of water. "
                + "A plant with no problems heals. At 0 health a plant dies and stays dead."));
        String[] typeExamples = {"Kale", "Basil", "Pansy", "Cactus"};
        String[][] typeRows = new String[typeExamples.length + 1][];
        typeRows[0] = new String[] {"Type", "Lost when short of water", "Healed after a good day"};
        for (int i = 0; i < typeExamples.length; i++) {
            Plant sample = ConfigReader.createPlant(typeExamples[i]);
            typeRows[i + 1] = new String[] {sample.getKind(), "" + sample.getDryDamage(),
                    "" + sample.getHealAmount()};
        }
        page.getChildren().add(helpTable(typeRows, true));

        page.getChildren().add(helpHeading("At the end of every day"));
        page.getChildren().add(helpText("1. The sprinklers give every living plant the water it still needs.\n"
                + "2. Climate control raises a temperature below 50 \u00B0F, or lowers one above 85 \u00B0F, "
                + "by up to 15 \u00B0F. For example, 120 \u00B0F becomes 105 \u00B0F.\n"
                + "3. Pest control sprays plants that have had pests since an earlier day. "
                + "New pests stay one night, so press Pest Control to remove them sooner.\n"
                + "4. Each plant uses its daily water and loses or gains health as described above.\n"
                + "5. A new day starts at 70 \u00B0F with new weather."));

        page.getChildren().add(helpHeading("The log file"));
        page.getChildren().add(helpText("Everything that happens is written to log.txt in the project "
                + "folder, one event per line: day, event, value, plants alive and details."));

        ScrollPane scroller = new ScrollPane(page);
        scroller.setFitToWidth(true);
        scroller.setStyle("-fx-background: #fbf8f1; -fx-background-color: #fbf8f1;");
        Button close = new Button("Close");
        close.setPrefWidth(90);
        close.setDefaultButton(true);
        HBox bottom = new HBox(close);
        bottom.setAlignment(Pos.CENTER_RIGHT);
        bottom.setPadding(new Insets(10, 16, 12, 16));
        VBox root = new VBox(scroller, bottom);
        VBox.setVgrow(scroller, Priority.ALWAYS);

        Scene scene = new Scene(root, 760, 640);
        URL css = GardenController.class.getResource("garden.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
        final Stage window = new Stage();
        window.setTitle("Garden Simulator Help");
        window.initOwner(gardenGrid.getScene().getWindow());
        window.setScene(scene);
        close.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                window.hide();
            }
        });
        return window;
    }

    private Label helpHeading(String text) {
        Label heading = new Label(text);
        heading.getStyleClass().add("section-title");
        heading.setStyle("-fx-font-size: 16;");
        heading.setPadding(new Insets(10, 0, 0, 0));
        return heading;
    }

    private Label helpText(String text) {
        Label body = new Label(text);
        body.setWrapText(true);
        body.setMinHeight(Region.USE_PREF_SIZE);
        return body;
    }

    private GridPane helpTable(String[][] rows, boolean hasHeader) {
        GridPane table = new GridPane();
        table.setHgap(16);
        table.setVgap(5);
        table.getStyleClass().add("card");
        for (int r = 0; r < rows.length; r++) {
            for (int c = 0; c < rows[r].length; c++) {
                Label cell = helpText(rows[r][c]);
                if (c == 0 || (r == 0 && hasHeader)) {
                    cell.setStyle("-fx-font-weight: bold;");
                }
                if (c < rows[r].length - 1) {
                    cell.setWrapText(false);
                    cell.setMinWidth(Region.USE_PREF_SIZE);
                }
                table.add(cell, c, r);
            }
        }
        return table;
    }

    private void refreshScreen() {
        try {
            Garden garden = api.getGarden();
            if (simulating && garden.getDay() != lastDaySeen) {
                lastDaySeen = garden.getDay();
                api.randomWeather();
                for (int i = 0; i < PESTS.length; i++) {
                    if (Math.random() < PEST_CHANCE) {
                        api.parasite(PESTS[i]);
                    }
                }
            }

            Weather weather = garden.getWeather();
            ImageView picture = weatherPicture(weather);
            if (picture != null) {
                weatherImage.setImage(picture.getImage());
            }
            weatherNameLabel.setText(describeWeather(weather));
            weatherTempLabel.setText(weather.getTemperature() + " \u00B0F");
            dayLabel.setText("Day " + garden.getDay());
            statusLabel.setText(garden.countAlivePlants() + " plants alive");

            for (int r = 0; r < ROWS; r++) {
                for (int c = 0; c < COLUMNS; c++) {
                    drawSquare(squares[r][c], cells[r][c]);
                }
            }

            String log = readDiary();
            if (!log.equals(logArea.getText())) {
                logArea.setText(log);
            }
        } catch (Exception e) {
            System.out.println("Screen update problem: " + e.getMessage());
        }
    }

    private void drawSquare(Button square, Plant p) {
        if (p == null) {
            square.setGraphic(null);
            return;
        }

        VBox plantAndBar = new VBox(6);
        plantAndBar.setAlignment(Pos.CENTER);
        ImageView plantPicture = makePicture(p.getSpecies().toLowerCase() + ".png", PLANT_PICTURE_SIZE);
        if (plantPicture != null) {
            plantAndBar.getChildren().add(plantPicture);
        }

        StackPane layers = new StackPane(plantAndBar);
        layers.prefWidthProperty().bind(square.widthProperty().subtract(10));
        layers.prefHeightProperty().bind(square.heightProperty().subtract(10));

        if (!p.isAlive()) {
            if (plantPicture != null) {
                plantPicture.setOpacity(0.3);
            }
        } else {
            plantAndBar.getChildren().add(makeHealthBar(p.getHealth()));

            if (p.hasPests()) {
                HBox pestBadge = new HBox(2);
                pestBadge.setAlignment(Pos.CENTER);
                pestBadge.getStyleClass().add("pest-badge");
                pestBadge.setMaxSize(HBox.USE_PREF_SIZE, HBox.USE_PREF_SIZE);
                ArrayList<String> pests = p.getCurrentPests();
                for (int i = 0; i < pests.size(); i++) {
                    ImageView pestPicture = makePicture(pestImageFile(pests.get(i)), PEST_PICTURE_SIZE);
                    if (pestPicture != null) {
                        pestBadge.getChildren().add(pestPicture);
                    }
                }
                layers.getChildren().add(pestBadge);
                StackPane.setAlignment(pestBadge, Pos.TOP_RIGHT);
            }
        }
        square.setGraphic(layers);
    }

    private ProgressBar makeHealthBar(int health) {
        String color;
        if (health >= 75) {
            color = "#4caf50";
        } else if (health >= 50) {
            color = "#9ccc65";
        } else if (health >= 25) {
            color = "#fbc02d";
        } else {
            color = "#e53935";
        }
        double filled = health / 100.0;
        if (filled < 0.15) {
            filled = 0.15;
        }
        ProgressBar bar = new ProgressBar(filled);
        bar.setPrefWidth(70);
        bar.getStyleClass().add("health-bar");
        bar.setStyle("-fx-accent: " + color + ";");
        return bar;
    }

    private String pestImageFile(String pestName) {
        for (int i = 0; i < PESTS.length; i++) {
            if (PESTS[i].equalsIgnoreCase(pestName)) {
                return PEST_IMAGES[i];
            }
        }
        return null;
    }

    private ImageView makePicture(String fileName, int size) {
        if (fileName == null) {
            return null;
        }
        Image picture = pictures.get(fileName);
        if (picture == null) {
            URL url = GardenController.class.getResource("images/" + fileName);
            if (url == null) {
                return null;
            }
            picture = new Image(url.toExternalForm());
            pictures.put(fileName, picture);
        }
        ImageView view = new ImageView(picture);
        view.setFitWidth(size);
        view.setFitHeight(size);
        view.setPreserveRatio(true);
        return view;
    }

    private String describeWeather(Weather weather) {
        return weather.getType().getLabel();
    }

    private ImageView weatherPicture(Weather weather) {
        return makePicture(weather.getType().getLabel().toLowerCase() + ".png", WEATHER_PICTURE_SIZE);
    }

    private String describePlanting() {
        ArrayList<Plant> plants = api.getGarden().getPlants();
        String line = "";
        int total = 0;
        for (int i = 0; i < PLANT_NAMES.length; i++) {
            int count = 0;
            for (int j = 0; j < plants.size(); j++) {
                if (plants.get(j).isAlive() && plants.get(j).getSpecies().equals(PLANT_NAMES[i])) {
                    count++;
                }
            }
            if (count > 0) {
                if (!line.equals("")) {
                    line = line + ", ";
                }
                line = line + count + " " + PLANT_NAMES[i];
                total = total + count;
            }
        }
        return "The garden started with " + total + " plants: " + line + ".";
    }

    private String readDiary() {
        ArrayList<String> lines = GardenLog.getRecentLines();

        ArrayList<String> days = new ArrayList<>();
        ArrayList<String> sentences = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String[] parts = lines.get(i).split(", ", 5);
            if (parts.length < 5 || parts[0].equals("DAY")) {
                continue;
            }
            String sentence = toSentence(parts[1], parts[2], parts[4]);
            if (sentence != null) {
                days.add(parts[0]);
                sentences.add(sentence);
            }
        }

        String diary = "";
        String lastDay = "";
        for (int i = sentences.size() - 1; i >= 0; i--) {
            if (!days.get(i).equals(lastDay)) {
                diary = diary + "\n--- Day " + days.get(i) + " ---\n";
                lastDay = days.get(i);
            }
            diary = diary + sentences.get(i) + "\n";
        }
        if (!plantedLine.equals("")) {
            diary = diary + "\n--- Start ---\n" + plantedLine;
        }
        return diary.trim();
    }

    private String toSentence(String event, String value, String details) {
        if (event.equals("WEATHER")) {
            return details.replace(" F", " \u00B0F") + ".";
        } else if (event.equals("RAIN")) {
            if (details.startsWith("Ignored")) {
                return null;
            }
            return "It rained " + value + ". Every plant got some water.";
        } else if (event.equals("TEMPERATURE")) {
            return "The temperature is now " + value + " \u00B0F.";
        } else if (event.equals("PARASITE")) {
            if (value.equals("none")) {
                return null;
            } else if (details.startsWith("No plant")) {
                return value + " came, but none of your plants are bothered by them.";
            }
            return value + " attacked " + numberBefore(details, " plant(s)") + " plant(s)!";
        } else if (event.equals("WATERING")) {
            if (value.equals("0")) {
                return null;
            }
            return "The sprinklers watered " + numberBefore(details, " dry plant(s)") + " thirsty plant(s).";
        } else if (event.equals("HEATING")) {
            return "It was too cold, so the heater warmed the garden to "
                    + details.substring(details.lastIndexOf("to ") + 3).replace(" F", " \u00B0F") + ".";
        } else if (event.equals("COOLING")) {
            return "It was too hot, so the cooler cooled the garden to "
                    + details.substring(details.lastIndexOf("to ") + 3).replace(" F", " \u00B0F") + ".";
        } else if (event.equals("PEST_CONTROL")) {
            if (value.equals("0")) {
                return null;
            }
            return "Pest control sprayed " + value + " plant(s) and removed the pests.";
        } else if (event.equals("PESTICIDE")) {
            return "You sprayed pesticide. Pests were removed from " + value + " plant(s).";
        } else if (event.equals("PLANT_STATUS")) {
            String plant = value;
            int space = value.indexOf(" ");
            if (space > 0) {
                plant = value.substring(space + 1) + " " + value.substring(0, space);
            }
            String reasons = plainReasons(details);
            if (details.startsWith("DIED")) {
                return plant + " died (" + reasons + ").";
            }
            return null;
        } else if (event.equals("ERROR")) {
            return "Something went wrong, but the garden keeps going.";
        }
        return null;
    }

    private String plainReasons(String details) {
        int open = details.indexOf("(");
        int close = details.indexOf(")");
        if (open < 0 || close < open) {
            return "";
        }
        String reasons = details.substring(open + 1, close);
        reasons = reasons.replace("not enough water", "thirsty");
        reasons = reasons.replace("bad temperature", "too hot or cold");
        reasons = reasons.replace("parasite ", "");
        return reasons;
    }

    private String numberBefore(String text, String words) {
        int end = text.indexOf(words);
        if (end <= 0) {
            return "some";
        }
        int start = text.lastIndexOf(" ", end - 1) + 1;
        return text.substring(start, end);
    }

    private void showInfo(String text) {
        messageText.setText(text);
        messageBox.setVisible(true);
    }

    @FXML
    protected void onMessageOkClick() {
        messageBox.setVisible(false);
    }
}
