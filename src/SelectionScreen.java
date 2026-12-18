import javafx.geometry.Insets; // adds empty space inside boxes
import javafx.geometry.Pos; // puts things in the center
import javafx.scene.Parent; // base type for a screen
import javafx.scene.control.Button; // a clickable button
import javafx.scene.control.ComboBox; // a drop-down list to pick from
import javafx.scene.control.Label; // shows text on the screen
import javafx.scene.layout.HBox; // puts things side by side
import javafx.scene.layout.Priority; // lets boxes grow to fill space
import javafx.scene.layout.VBox; // puts things on top of each other

/**
 * The first screen where players pick their cars and number of laps.
 */
public class SelectionScreen extends VBox {

    private ComboBox<String> player1VehicleCombo; // drop-down list for Player 1's car
    private ComboBox<String> player2VehicleCombo; // drop-down list for Player 2's car
    private ComboBox<Integer> lapsCombo; // drop-down list for laps (1, 3, or 5)
    private Label p1StatsLabel; // text box showing Player 1's car info
    private Label p2StatsLabel; // text box showing Player 2's car info
    private Button startRaceButton; // the "Start Race" button
    private Runnable onStartRace; // what to do when "Start Race" is clicked

    /**
     * Builds the selection screen.
     */
    public SelectionScreen() {
        initControls(); // 1. make the buttons, lists, and text boxes
        buildLayout(); // 2. put them on the screen and add colors
        wireEvents(); // 3. make clicks do something
        updateStatsPreview(); // 4. show the car info right away
    }

    /**
     * Makes all the buttons, lists, and text boxes.
     */
    private void initControls() {
        player1VehicleCombo = new ComboBox<>(); // make Player 1's list
        player1VehicleCombo.getItems().addAll("Sports Car", "Truck", "Bike"); // add the 3 choices
        player1VehicleCombo.setValue("Sports Car"); // start with "Sports Car"
        player1VehicleCombo.setMaxWidth(Double.MAX_VALUE); // make the list as wide as the box

        player2VehicleCombo = new ComboBox<>(); // make Player 2's list
        player2VehicleCombo.getItems().addAll("Sports Car", "Truck", "Bike"); // add the 3 choices
        player2VehicleCombo.setValue("Bike"); // start with "Bike"
        player2VehicleCombo.setMaxWidth(Double.MAX_VALUE); // make the list as wide as the box

        lapsCombo = new ComboBox<>(); // make the laps list
        lapsCombo.getItems().addAll(1, 3, 5); // add 1, 3, and 5 laps
        lapsCombo.setValue(3); // start with 3 laps

        p1StatsLabel = new Label(); // make Player 1's info text
        p1StatsLabel.setWrapText(true); // go to next line if text is long

        p2StatsLabel = new Label(); // make Player 2's info text
        p2StatsLabel.setWrapText(true); // go to next line if text is long

        startRaceButton = new Button("Start Race"); // make the Start Race button
    }

    /**
     * Puts everything in place and sets colors and sizes.
     */
    private void buildLayout() {
        setAlignment(Pos.CENTER); // put everything in the center
        setSpacing(24); // space between rows
        setPadding(new Insets(32)); // space around the edges
        setStyle("-fx-background-color: #111827;"); // dark background color

        Label titleLabel = new Label("TOP-DOWN RACING"); // big title
        titleLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #f9fafb;"); // big white bold text

        Label subtitleLabel = new Label("Choose your vehicles and number of laps"); // small text under title
        subtitleLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #9ca3af;"); // small gray text

        VBox headerBox = new VBox(6, titleLabel, subtitleLabel); // put title and small text together
        headerBox.setAlignment(Pos.CENTER); // center them

        // Make one box for Player 1 (blue) and one box for Player 2 (orange)
        VBox p1Card = createPlayerCard("Player 1 (WASD)", "#38bdf8", player1VehicleCombo, p1StatsLabel);
        VBox p2Card = createPlayerCard("Player 2 (Arrows)", "#fb923c", player2VehicleCombo, p2StatsLabel);

        HBox cardsRow = new HBox(20, p1Card, p2Card); // put both player boxes side by side
        cardsRow.setAlignment(Pos.CENTER); // center the row
        HBox.setHgrow(p1Card, Priority.ALWAYS); // let Player 1 box grow to fit
        HBox.setHgrow(p2Card, Priority.ALWAYS); // let Player 2 box grow to fit

        Label lapsLabel = new Label("Number of Laps:"); // text next to laps list
        lapsLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #e5e7eb;");

        lapsCombo.setStyle("-fx-font-size: 14px;"); // text size for laps list
        HBox lapsBox = new HBox(12, lapsLabel, lapsCombo); // put laps text and list side by side
        lapsBox.setAlignment(Pos.CENTER); // center them

        // Green Start Race button with white bold text and rounded corners
        startRaceButton.setStyle(
                "-fx-background-color: #10b981; -fx-text-fill: white; "
                + "-fx-font-size: 16px; -fx-font-weight: bold; "
                + "-fx-padding: 12 36 12 36; -fx-background-radius: 8; -fx-cursor: hand;"
        );

        // Put all parts on the screen from top to bottom
        getChildren().addAll(headerBox, cardsRow, lapsBox, startRaceButton);
    }

    /**
     * Makes one player's card box with a colored border.
     */
    private VBox createPlayerCard(String title, String accentColor,
                                  ComboBox<String> vehicleCombo, Label statsLabel) {
        Label playerLabel = new Label(title); // e.g. "Player 1 (WASD)"
        playerLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + ";");

        Label chooseLabel = new Label("Select Vehicle:"); // small prompt text
        chooseLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #d1d5db;");

        vehicleCombo.setStyle("-fx-font-size: 14px;"); // text size for drop-down

        // Dark box for the car speed and info
        statsLabel.setStyle(
                "-fx-font-size: 13px; -fx-text-fill: #e5e7eb; "
                + "-fx-background-color: #111827; -fx-padding: 12; -fx-background-radius: 6;"
        );
        statsLabel.setMaxWidth(Double.MAX_VALUE); // fill the width of the card

        VBox card = new VBox(12, playerLabel, chooseLabel, vehicleCombo, statsLabel); // stack them vertically
        card.setPadding(new Insets(20)); // space inside the box
        card.setPrefWidth(280); // box width
        // Gray box with rounded corners and colored border
        card.setStyle(
                "-fx-background-color: #1f2937; -fx-background-radius: 10; "
                + "-fx-border-color: " + accentColor + "; -fx-border-width: 1.5; -fx-border-radius: 10;"
        );
        return card;
    }

    /**
     * Connects clicks and choices to code.
     */
    private void wireEvents() {
        player1VehicleCombo.setOnAction(e -> updateStatsPreview()); // update info when Player 1 picks a car
        player2VehicleCombo.setOnAction(e -> updateStatsPreview()); // update info when Player 2 picks a car
        startRaceButton.setOnAction(e -> {
            if (onStartRace != null) { // if we have a start action
                onStartRace.run(); // run startRace() in GameApp
            }
        });
    }

    /**
     * Makes a temporary car just to read its speed and info.
     */
    private Vehicle createVehicle(String vehicleType) {
        if (vehicleType == null) {
            return new SportsCar();
        }
        switch (vehicleType) {
            case "Truck":
                return new Truck();
            case "Bike":
                return new Bike();
            case "Sports Car":
            case "SportsCar":
            default:
                return new SportsCar();
        }
    }

    /**
     * Writes the car's speed, acceleration, handling, and special effect into one text.
     */
    private String formatVehicleStats(String vehicleType) {
        Vehicle v = createVehicle(vehicleType); // make a temporary car to read its numbers
        return String.format(
                "Top Speed: %.0f%nAcceleration: %.0f%nHandling: %.0f%nSpecial: %s",
                v.getMaxSpeed(), v.getAcceleration(), v.getHandling(), v.getSpecialEffect()
        );
    }

    /**
     * Returns this screen so GameApp can show it.
     */
    public Parent getRoot() {
        return this;
    }

    /**
     * Gets the car name Player 1 picked.
     */
    public String getSelectedVehicle1() {
        return player1VehicleCombo.getValue();
    }

    /**
     * Gets the car name Player 2 picked.
     */
    public String getSelectedVehicle2() {
        return player2VehicleCombo.getValue();
    }

    /**
     * Gets the number of laps picked (or 3 if empty).
     */
    public int getSelectedLaps() {
        Integer laps = lapsCombo.getValue();
        return laps != null ? laps : 3;
    }

    /**
     * Updates the info text for both players.
     */
    public void updateStatsPreview() {
        p1StatsLabel.setText(formatVehicleStats(getSelectedVehicle1()));
        p2StatsLabel.setText(formatVehicleStats(getSelectedVehicle2()));
    }

    /**
     * Saves the action to run when "Start Race" is clicked.
     */
    public void setOnStartRace(Runnable action) {
        this.onStartRace = action;
    }
}
