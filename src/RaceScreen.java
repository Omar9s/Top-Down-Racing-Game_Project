import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class RaceScreen extends BorderPane {

    private Pane arena = new Pane();
    private Label countdownLabel = new Label();
    private Label player1HUD = hudLabel("#38bdf8");
    private Label player2HUD = hudLabel("#fb3c3c");
    private Label timerLabel = hudLabel("#10b981");
    private boolean debugMode;

    private static final Image CAR1 = img("car1.png.png"); // changed
    private static final Image CAR2 = img("car2.png.png"); // changed

    private static final String IMG_DIR = "F:/top down racing game/Top-Down-Racing-Game_Project/src/images/";

    // tries the classpath, then the project folder, then the absolute folder
    private static Image img(String name) {
        java.net.URL url = RaceScreen.class.getResource("/images/" + name);
        if (url != null) {
            Image im = load(url.toExternalForm());
            if (im != null) return im;
        }
        String[] dirs = {IMG_DIR, "images/", "src/images/", "../images/"};
        for (String d : dirs) {
            java.io.File f = new java.io.File(d + name);
            if (!f.exists()) continue;
            Image im = load(f.toURI().toString());
            if (im != null) return im;
        }
        System.out.println("WARNING: image not found: " + name);
        return null;
    }

    private static Image load(String url) {
        try {
            Image im = new Image(url);
            return im.isError() ? null : im;
        } catch (Exception e) {
            return null;
        }
    }

    public RaceScreen() {
        this(1000, 700);
    }

    public RaceScreen(double width, double height) {
        arena.setPrefSize(width, height);
        timerLabel.setText("00:00.0");

        countdownLabel.setVisible(false);
        countdownLabel.setMouseTransparent(true);
        countdownLabel.setStyle("-fx-font-size: 72px; -fx-font-weight: bold; -fx-text-fill: #facc15; -fx-background-color: rgba(0,0,0,0.65); -fx-padding: 12 32; -fx-background-radius: 12;");

        Region s1 = new Region(), s2 = new Region();
        HBox.setHgrow(s1, Priority.ALWAYS);
        HBox.setHgrow(s2, Priority.ALWAYS);

        HBox topBar = new HBox(16, player1HUD, s1, timerLabel, s2, player2HUD);
        topBar.setAlignment(Pos.CENTER);
        topBar.setPadding(new Insets(10, 20, 10, 20));
        topBar.setStyle("-fx-background-color: #1f2937;");

        setTop(topBar);
        setCenter(new StackPane(arena, countdownLabel));
    }

    // draw track background, road, grass island, finish line, and objects
    public void drawTrack(Track track) {
        ((StackPane) getCenter()).getChildren().removeIf(n -> "popup".equals(n.getId()));
        arena.getChildren().clear();

        double w = arena.getPrefWidth(), h = arena.getPrefHeight();
        double m = 40, road = 170, inner = m + road;

        Image trackPic = img("track.png.jpeg"); // changed
        if (trackPic != null) {
            ImageView bg = new ImageView(trackPic);
            bg.setFitWidth(w);
            bg.setFitHeight(h);
            arena.getChildren().add(bg);
        } else {
            arena.getChildren().addAll(
                    rect(0, 0, w, h, "#14532d"),
                    rect(m, m, w - 2 * m, h - 2 * m, "#374151"),
                    rect(inner, inner, w - 2 * inner, h - 2 * inner, "#166534")
            );

            // finish line at bottom straight
            double lineX = w / 2.0, topY = h - inner, tile = 10;
            for (int r = 0; r < (int) Math.ceil(road / tile); r++) {
                for (int c = 0; c < 2; c++) {
                    Rectangle sq = new Rectangle(lineX - tile + c * tile, topY + r * tile, tile, Math.min(tile, topY + road - (topY + r * tile)));
                    sq.setFill((r + c) % 2 == 0 ? Color.WHITE : Color.BLACK);
                    arena.getChildren().add(sq);
                }
            }
        }

        if (track != null) drawTrackObjects(track);
    }

    private void drawTrackObjects(Track track) {
        arena.getChildren().removeIf(n -> "obj".equals(n.getId()));
        for (TrackObject obj : track.getTrackObjects()) {
            if (!obj.isActive()) continue;

            Shape s = switch (obj.getKind()) {
                case "OBSTACLE" -> rect(obj.getX(), obj.getY(), obj.getWidth(), obj.getHeight(), "#ef4444");
                case "BOOST" -> rect(obj.getX(), obj.getY(), obj.getWidth(), obj.getHeight(), "#0ea5e9");
                case "OIL_SPILL" -> new Ellipse(obj.getX() + obj.getWidth() / 2, obj.getY() + obj.getHeight() / 2, obj.getWidth() * 0.6, obj.getHeight() * 0.5);
                default -> null;
            };
            if (s != null) {
                if ("OIL_SPILL".equals(obj.getKind())) s.setFill(Color.web("#1e1b4b", 0.9));
                s.setId("obj");
                arena.getChildren().add(s);
            }
        }
    }

    // redraw vehicles at their current position and rotation
    public void drawVehicles(List<Vehicle> vehicles) {
        arena.getChildren().removeIf(n -> "car".equals(n.getId()));
        if (vehicles == null) return;

        for (int i = 0; i < vehicles.size(); i++) {
            Vehicle v = vehicles.get(i);
            if (v == null) continue;

            String color = (i == 0) ? "#38bdf8" : "#fb923c";
            Rectangle body = (v instanceof Truck) ? rect(-18, -11, 36, 22, color)
                    : (v instanceof Bike) ? rect(-13, -5, 26, 10, color)
                    : rect(-15, -9, 30, 18, color);
            body.setStroke(Color.WHITE);

            Image carPic = (i == 0) ? CAR1 : CAR2;
            body.setVisible(carPic == null || !(v instanceof SportsCar));

            ImageView carImg = (carPic == null) ? null : new ImageView(carPic);
            if (carImg != null) {
                carImg.setFitWidth(30);
                carImg.setFitHeight(18);
                carImg.setPreserveRatio(true);
                carImg.setX(-15);
                carImg.setY(-9);
            }

            Group node = (carImg == null) ? new Group(body) : new Group(body, carImg);
            node.setId("car");
            node.setTranslateX(v.getX());
            node.setTranslateY(v.getY());
            node.setRotate(v.getHeading());
            arena.getChildren().add(node);

            if (debugMode) {
                Circle dot = new Circle(v.getX(), v.getY(), 3, Color.LIME);
                dot.setId("car");
                arena.getChildren().add(dot);
            }
        }
    }

    // update player HUD labels, timer, and active track objects
    public void updateHUD(Race race) {
        if (race == null) return;
        int laps = race.getRequiredLaps();

        if (race.getPlayer1() != null) {
            Player p1 = race.getPlayer1();
            player1HUD.setText(String.format("%s (%s) | Lap %d/%d | %.0f", p1.getName(), p1.getVehicle().getName(), p1.getCurrentLap(laps), laps, p1.getVehicle().getSpeed()));
        }
        if (race.getPlayer2() != null) {
            Player p2 = race.getPlayer2();
            player2HUD.setText(String.format("%s (%s) | Lap %d/%d | %.0f", p2.getName(), p2.getVehicle().getName(), p2.getCurrentLap(laps), laps, p2.getVehicle().getSpeed()));
        }

        double t = race.getElapsedTime();
        timerLabel.setText(String.format("%02d:%04.1f", (int) (t / 60), t % 60));
        if (race.getTrack() != null) drawTrackObjects(race.getTrack());
    }

    // show or hide center countdown text
    public void showCountdown(String text) {
        boolean show = text != null && !text.isBlank();
        countdownLabel.setVisible(show);
        if (show) countdownLabel.setText(text);
    }

    // show end-of-race winner popup
    public void showWinnerPopup(Player winner, double elapsed, Runnable onRestart, Runnable onMenu) {
        StackPane center = (StackPane) getCenter();
        center.getChildren().removeIf(n -> "popup".equals(n.getId()));

        Label title = new Label((winner != null ? winner.getName() : "No Winner") + " Wins!");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #facc15;");
        Label time = new Label(String.format("Time: %.2f s", elapsed));
        time.setStyle("-fx-font-size: 16px; -fx-text-fill: white;");

        Button restart = new Button("Play Again");
        restart.setOnAction(e -> { center.getChildren().removeIf(n -> "popup".equals(n.getId())); if (onRestart != null) onRestart.run(); });
        Button menu = new Button("Back to Menu");
        menu.setOnAction(e -> { center.getChildren().removeIf(n -> "popup".equals(n.getId())); if (onMenu != null) onMenu.run(); });

        VBox box = new VBox(16, title, time, new HBox(14, restart, menu));
        box.setId("popup");
        box.setAlignment(Pos.CENTER);
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        box.setPadding(new Insets(28, 40, 28, 40));
        box.setStyle("-fx-background-color: rgba(17,24,39,0.94); -fx-background-radius: 12; -fx-border-color: #facc15; -fx-border-width: 2; -fx-border-radius: 12;");
        center.getChildren().add(box);
    }

    private static Label hudLabel(String border) {
        Label l = new Label();
        l.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #f9fafb; -fx-background-color: #111827; -fx-padding: 8 14; -fx-background-radius: 8; -fx-border-color: " + border + "; -fx-border-width: 1.5; -fx-border-radius: 8;");
        return l;
    }

    private static Rectangle rect(double x, double y, double w, double h, String color) {
        Rectangle r = new Rectangle(x, y, w, h);
        r.setFill(Color.web(color));
        return r;
    }
}