import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Vehicle and lap selection screen shown before the race starts.
 */
public class SelectionScreen extends VBox {

    private ComboBox<String> player1VehicleCombo;
    private ComboBox<String> player2VehicleCombo;
    private ComboBox<Integer> lapsCombo;
    private Label p1StatsLabel;
    private Label p2StatsLabel;
    private Button startRaceButton;
    private Runnable onStartRace;

    public SelectionScreen() {
        initControls();
        buildLayout();
        wireEvents();
        updateStatsPreview();
    }

    private void initControls() {
        player1VehicleCombo = new ComboBox<>();
        player1VehicleCombo.getItems().addAll("Sports Car", "Truck", "Bike");
        player1VehicleCombo.setValue("Sports Car");
        player1VehicleCombo.setMaxWidth(Double.MAX_VALUE);

        player2VehicleCombo = new ComboBox<>();
        player2VehicleCombo.getItems().addAll("Sports Car", "Truck", "Bike");
        player2VehicleCombo.setValue("Bike");
        player2VehicleCombo.setMaxWidth(Double.MAX_VALUE);

        lapsCombo = new ComboBox<>();
        lapsCombo.getItems().addAll(1, 3, 5);
        lapsCombo.setValue(3);

        p1StatsLabel = new Label();
        p1StatsLabel.setWrapText(true);

        p2StatsLabel = new Label();
        p2StatsLabel.setWrapText(true);

        startRaceButton = new Button("Start Race");
    }

    private void buildLayout() {
        setAlignment(Pos.CENTER);
        setSpacing(24);
        setPadding(new Insets(32));
        setStyle("-fx-background-color: #111827;");

        Label titleLabel = new Label("TOP-DOWN RACING");
        titleLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #f9fafb;");

        Label subtitleLabel = new Label("Choose your vehicles and number of laps");
        subtitleLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #9ca3af;");

        VBox headerBox = new VBox(6, titleLabel, subtitleLabel);
        headerBox.setAlignment(Pos.CENTER);

        VBox p1Card = createPlayerCard("Player 1 (WASD)", "#38bdf8", player1VehicleCombo, p1StatsLabel);
        VBox p2Card = createPlayerCard("Player 2 (Arrows)", "#fb923c", player2VehicleCombo, p2StatsLabel);

        HBox cardsRow = new HBox(20, p1Card, p2Card);
        cardsRow.setAlignment(Pos.CENTER);
        HBox.setHgrow(p1Card, Priority.ALWAYS);
        HBox.setHgrow(p2Card, Priority.ALWAYS);

        Label lapsLabel = new Label("Number of Laps:");
        lapsLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #e5e7eb;");

        lapsCombo.setStyle("-fx-font-size: 14px;");
        HBox lapsBox = new HBox(12, lapsLabel, lapsCombo);
        lapsBox.setAlignment(Pos.CENTER);

        startRaceButton.setStyle(
                "-fx-background-color: #10b981; -fx-text-fill: white; "
                + "-fx-font-size: 16px; -fx-font-weight: bold; "
                + "-fx-padding: 12 36 12 36; -fx-background-radius: 8; -fx-cursor: hand;"
        );

        getChildren().addAll(headerBox, cardsRow, lapsBox, startRaceButton);
    }

    private VBox createPlayerCard(String title, String accentColor,
                                  ComboBox<String> vehicleCombo, Label statsLabel) {
        Label playerLabel = new Label(title);
        playerLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + ";");

        Label chooseLabel = new Label("Select Vehicle:");
        chooseLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #d1d5db;");

        vehicleCombo.setStyle("-fx-font-size: 14px;");

        statsLabel.setStyle(
                "-fx-font-size: 13px; -fx-text-fill: #e5e7eb; "
                + "-fx-background-color: #111827; -fx-padding: 12; -fx-background-radius: 6;"
        );
        statsLabel.setMaxWidth(Double.MAX_VALUE);

        VBox card = new VBox(12, playerLabel, chooseLabel, vehicleCombo, statsLabel);
        card.setPadding(new Insets(20));
        card.setPrefWidth(280);
        card.setStyle(
                "-fx-background-color: #1f2937; -fx-background-radius: 10; "
                + "-fx-border-color: " + accentColor + "; -fx-border-width: 1.5; -fx-border-radius: 10;"
        );
        return card;
    }

    private void wireEvents() {
        player1VehicleCombo.setOnAction(e -> updateStatsPreview());
        player2VehicleCombo.setOnAction(e -> updateStatsPreview());
        startRaceButton.setOnAction(e -> {
            if (onStartRace != null) {
                onStartRace.run();
            }
        });
    }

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

    private String formatVehicleStats(String vehicleType) {
        Vehicle v = createVehicle(vehicleType);
        return String.format(
                "Top Speed: %.0f%nAcceleration: %.0f%nHandling: %.0f%nSpecial: %s",
                v.getMaxSpeed(), v.getAcceleration(), v.getHandling(), v.getSpecialEffect()
        );
    }

    public Parent getRoot() {
        return this;
    }

    public String getSelectedVehicle1() {
        return player1VehicleCombo.getValue();
    }

    public String getSelectedVehicle2() {
        return player2VehicleCombo.getValue();
    }

    public int getSelectedLaps() {
        Integer laps = lapsCombo.getValue();
        return laps != null ? laps : 3;
    }

    public void updateStatsPreview() {
        p1StatsLabel.setText(formatVehicleStats(getSelectedVehicle1()));
        p2StatsLabel.setText(formatVehicleStats(getSelectedVehicle2()));
    }

    public void setOnStartRace(Runnable action) {
        this.onStartRace = action;
    }
}
