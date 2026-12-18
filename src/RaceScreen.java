import java.util.List; // lets us use a list of cars
import javafx.geometry.Insets; // lets us add empty space inside boxes
import javafx.geometry.Pos; // lets us center items on the screen
import javafx.scene.Group; // groups a car's box and picture together so they move as one
import javafx.scene.control.Button; // a button the user can click
import javafx.scene.control.Label; // shows text on the screen
import javafx.scene.layout.*; // gives us layout boxes (BorderPane, Pane, HBox, VBox, StackPane, Region)
import javafx.scene.paint.Color; // gives us colors
import javafx.scene.shape.*; // gives us shapes like Rectangle and Circle
import javafx.scene.image.Image; // holds a picture file
import javafx.scene.image.ImageView; // shows a picture on the screen

/**
 * Draws the race screen: top bar, track, objects, cars, and winner box.
 */
public class RaceScreen extends BorderPane {

    private Pane arena = new Pane(); // the race area where track, objects, and cars are drawn
    private Label countdownLabel = new Label(); // big text in the middle for "3", "2", "1", "GO!"
    private Label player1HUD = hudLabel("#38bdf8"); // Player 1's info box at the top (blue border)
    private Label player2HUD = hudLabel("#fb3c3c"); // Player 2's info box at the top (red border)
    private Label timerLabel = hudLabel("#10b981"); // timer box at the top middle (green border)
    private boolean debugMode; // if true, draws a green dot in the middle of each car

    // Load all pictures once when the game starts
    private static final Image CAR1 = img("car1.png.png"); // picture for Player 1's car
    private static final Image CAR2 = img("car2.png.png"); // picture for Player 2's car
    private static final Image BIKE1 = img("bike1.png.png"); // picture for Player 1's bike
    private static final Image BIKE2 = img("bike2.png.png"); // picture for Player 2's bike
    private static final Image TRUCK1 = img("truck1.png.png"); // picture for Player 1's truck
    private static final Image TRUCK2 = img("truck2.png.png"); // picture for Player 2's truck
    private static final Image OBSTACLE_IMG = img("obstacle.png"); // picture for obstacle
    private static final Image BOOST_IMG = img("boost.png"); // picture for speed boost
    private static final Image OIL_IMG = img("oil.png"); // picture for oil spill

    // Extra folder path on the PC to look for pictures
    private static final String IMG_DIR = "F:/top down racing game/Top-Down-Racing-Game_Project/src/images/";

    /**
     * Looks for a picture file and loads it. Returns null if not found.
     */
    private static Image img(String name) {
        java.net.URL url = RaceScreen.class.getResource("/images/" + name); // look inside the app's /images/ folder
        if (url != null) { // if we found it there
            Image im = load(url.toExternalForm()); // try to load the picture
            if (im != null) return im; // if it loaded, return it
        }
        String[] dirs = {IMG_DIR, "images/", "src/images/", "../images/"}; // list of folders on the PC to check
        for (String d : dirs) { // check each folder one by one
            java.io.File f = new java.io.File(d + name); // look for the file in this folder
            if (!f.exists()) continue; // if the file is not here, skip to the next folder
            Image im = load(f.toURI().toString()); // try to load the picture from this file
            if (im != null) return im; // if it loaded, return it
        }
        System.out.println("WARNING: image not found: " + name); // print a message if picture was not found
        return null; // return null so the game uses a colored box instead
    }

    /**
     * Loads a picture safely without crashing the game if something goes wrong.
     */
    private static Image load(String url) {
        try {
            Image im = new Image(url); // load the picture from the path
            return im.isError() ? null : im; // if the picture is broken return null, else return it
        } catch (Exception e) {
            return null; // if there was an error, return null
        }
    }

    /**
     * Default constructor: makes a 1000x700 race screen.
     */
    public RaceScreen() {
        this(1000, 700); // call the other constructor with 1000 and 700
    }

    /**
     * Builds the top bar and the race area.
     */
    public RaceScreen(double width, double height) {
        arena.setPrefSize(width, height); // set the width and height of the race area
        timerLabel.setText("00:00.0"); // set the starting timer text

        countdownLabel.setVisible(false); // hide the countdown text at the start
        countdownLabel.setMouseTransparent(true); // let mouse clicks pass through the countdown text
        // Make countdown text big, bold, yellow, with a dark rounded box behind it
        countdownLabel.setStyle("-fx-font-size: 72px; -fx-font-weight: bold; -fx-text-fill: #facc15; -fx-background-color: rgba(0,0,0,0.65); -fx-padding: 12 32; -fx-background-radius: 12;");

        Region s1 = new Region(), s2 = new Region(); // two empty boxes used as spaces
        HBox.setHgrow(s1, Priority.ALWAYS); // let space 1 grow to push Player 1 left and timer middle
        HBox.setHgrow(s2, Priority.ALWAYS); // let space 2 grow to push Player 2 right and timer middle

        HBox topBar = new HBox(16, player1HUD, s1, timerLabel, s2, player2HUD); // put Player 1, space, timer, space, Player 2 in a row
        topBar.setAlignment(Pos.CENTER); // center items up and down in the row
        topBar.setPadding(new Insets(10, 20, 10, 20)); // add space around the inside of the top bar
        topBar.setStyle("-fx-background-color: #1f2937;"); // dark gray color for the top bar

        setTop(topBar); // put the top bar at the top of the screen
        setCenter(new StackPane(arena, countdownLabel)); // put countdown text on top of the race area in the middle
    }

    /**
     * Draws the track background and all track objects.
     */
    public void drawTrack(Track track) {
        ((StackPane) getCenter()).getChildren().removeIf(n -> "popup".equals(n.getId())); // remove any old winner box
        arena.getChildren().clear(); // erase everything in the race area

        double w = arena.getPrefWidth(), h = arena.getPrefHeight(); // get width and height of the race area
        double m = 40, road = 170, inner = m + road; // sizes for drawing grass and road if no picture is found

        Image trackPic = img("track.png.jpeg"); // load the track picture
        if (trackPic != null) { // if we found the track picture
            ImageView bg = new ImageView(trackPic); // make a picture node for the track
            bg.setFitWidth(w); // stretch it to match the arena width
            bg.setFitHeight(h); // stretch it to match the arena height
            arena.getChildren().add(bg); // add the track picture to the race area
        } else {
            // If no track picture, draw outer green grass, gray road, and inner green grass
            arena.getChildren().addAll(
                    rect(0, 0, w, h, "#14532d"), // outer green grass
                    rect(m, m, w - 2 * m, h - 2 * m, "#374151"), // gray road
                    rect(inner, inner, w - 2 * inner, h - 2 * inner, "#166534") // inner green grass island
            );

            // Draw a black-and-white finish line at the bottom of the track
            double lineX = w / 2.0, topY = h - inner, tile = 10; // middle X, top Y of bottom road, and 10px square size
            for (int r = 0; r < (int) Math.ceil(road / tile); r++) { // loop down the rows of the finish line
                for (int c = 0; c < 2; c++) { // loop across the 2 columns of squares
                    Rectangle sq = new Rectangle(lineX - tile + c * tile, topY + r * tile, tile, Math.min(tile, topY + road - (topY + r * tile))); // make one square
                    sq.setFill((r + c) % 2 == 0 ? Color.WHITE : Color.BLACK); // make it white or black like a checkerboard
                    arena.getChildren().add(sq); // add the square to the race area
                }
            }
        }

        if (track != null) drawTrackObjects(track); // if track exists, draw obstacles, boosts, and oil spills
    }

    /**
     * Draws all active obstacles, boosts, and oil spills on the track.
     */
    private void drawTrackObjects(Track track) {
        arena.getChildren().removeIf(n -> "obj".equals(n.getId())); // remove old track objects first
        for (TrackObject obj : track.getTrackObjects()) { // loop through every object on the track
            if (!obj.isActive()) { // if this object was already hit and turned off
                continue; // skip it and do not draw it
            }

            Image pic = null; // will hold the picture for this object
            if (obj.getKind().equals("OBSTACLE")) { // if it is an obstacle
                pic = OBSTACLE_IMG; // use the obstacle picture
            }
            if (obj.getKind().equals("BOOST")) { // if it is a boost pad
                pic = BOOST_IMG; // use the boost picture
            }
            if (obj.getKind().equals("OIL_SPILL")) { // if it is an oil spill
                pic = OIL_IMG; // use the oil picture
            }

            ImageView view = new ImageView(pic); // make a picture node for this object
            view.setFitWidth(obj.getWidth()); // set the picture width
            view.setFitHeight(obj.getHeight()); // set the picture height
            view.setPreserveRatio(true); // do not stretch the picture out of shape
            view.setX(obj.getX()); // put it at the object's X position
            view.setY(obj.getY()); // put it at the object's Y position

            if (obj.getKind().equals("BOOST") && obj.getY() < arena.getPrefHeight() / 2) { // if boost is on the top half of the track
                view.setRotate(180); // flip it 180 degrees so arrows point the right way
            }

            view.setId("obj"); // tag it as "obj" so we can easily remove and redraw it later
            arena.getChildren().add(view); // add it to the race area
        }
    }

    /**
     * Draws all cars at their current places and angles.
     */
    public void drawVehicles(List<Vehicle> vehicles) {
        arena.getChildren().removeIf(n -> "car".equals(n.getId())); // remove old car drawings first
        if (vehicles == null) return; // if there is no list of cars, stop here

        for (int i = 0; i < vehicles.size(); i++) { // loop through each car (i=0 is Player 1, i=1 is Player 2)
            Vehicle v = vehicles.get(i); // get the current car
            if (v == null) continue; // skip if empty

            String color = (i == 0) ? "#38bdf8" : "#fb923c"; // blue for Player 1, orange for Player 2
            Rectangle body = (v instanceof Truck) ? rect(-18, -11, 36, 22, color) // big box if Truck
                    : (v instanceof Bike) ? rect(-13, -5, 26, 10, color) // thin box if Bike
                    : rect(-15, -9, 30, 18, color); // normal box if SportsCar
            body.setStroke(Color.WHITE); // white outline around the backup box

            Image carPic; // will hold the vehicle picture
            if (v instanceof Truck) { // if this vehicle is a Truck
                carPic = (i == 0) ? TRUCK1 : TRUCK2; // pick Truck 1 or Truck 2 picture
            } else if (v instanceof Bike) { // if this vehicle is a Bike
                carPic = (i == 0) ? BIKE1 : BIKE2; // pick Bike 1 or Bike 2 picture
            } else { // otherwise it is a SportsCar
                carPic = (i == 0) ? CAR1 : CAR2; // pick Car 1 or Car 2 picture
            }
            body.setVisible(carPic == null); // only show the colored box if the picture is missing

            ImageView carImg = (carPic == null) ? null : new ImageView(carPic); // make picture node if picture exists
            if (carImg != null) { // if we have a picture
                carImg.setFitWidth(40); // set picture width to 40
                carImg.setFitHeight(24); // set picture height to 24
                carImg.setPreserveRatio(true); // keep picture proportions
                carImg.setX(-20); // center the picture left/right
                carImg.setY(-12); // center the picture up/down
            }

            Group node = (carImg == null) ? new Group(body) : new Group(body, carImg); // put box and picture in one group
            node.setId("car"); // tag it as "car" so we can remove it next frame
            node.setTranslateX(v.getX()); // move car to its X position
            node.setTranslateY(v.getY()); // move car to its Y position
            node.setRotate(v.getHeading()); // turn car to match its driving angle
            arena.getChildren().add(node); // add the car to the race area

            if (debugMode) { // if debug mode is on
                Circle dot = new Circle(v.getX(), v.getY(), 3, Color.LIME); // draw a small green dot at the car's center
                dot.setId("car"); // tag it as "car" so it gets cleaned up too
                arena.getChildren().add(dot); // add the dot to the race area
            }
        }
    }

    /**
     * Updates the top bar text (laps, speed, timer) and refreshes objects on the track.
     */
    public void updateHUD(Race race) {
        if (race == null) return; // stop if there is no race
        int laps = race.getRequiredLaps(); // get total laps needed to win

        if (race.getPlayer1() != null) { // if Player 1 exists
            Player p1 = race.getPlayer1(); // get Player 1
            // Show: "Player 1 (Car) | Lap 1/3 | 120"
            player1HUD.setText(String.format("%s (%s) | Lap %d/%d | %.0f", p1.getName(), p1.getVehicle().getName(), p1.getCurrentLap(laps), laps, p1.getVehicle().getSpeed()));
        }
        if (race.getPlayer2() != null) { // if Player 2 exists
            Player p2 = race.getPlayer2(); // get Player 2
            // Show: "Player 2 (Bike) | Lap 1/3 | 110"
            player2HUD.setText(String.format("%s (%s) | Lap %d/%d | %.0f", p2.getName(), p2.getVehicle().getName(), p2.getCurrentLap(laps), laps, p2.getVehicle().getSpeed()));
        }

        double t = race.getElapsedTime(); // get how many seconds the race has been running
        timerLabel.setText(String.format("%02d:%04.1f", (int) (t / 60), t % 60)); // format time as MM:SS.s
        if (race.getTrack() != null) drawTrackObjects(race.getTrack()); // redraw objects so hit obstacles disappear
    }

    /**
     * Shows or hides the big countdown text in the middle.
     */
    public void showCountdown(String text) {
        boolean show = text != null && !text.isBlank(); // true if there is text to show
        countdownLabel.setVisible(show); // show or hide the label
        if (show) countdownLabel.setText(text); // set the text (e.g. "3", "2", "1", "GO!")
    }

    /**
     * Shows the winner box in the middle when the race ends.
     */
    public void showWinnerPopup(Player winner, double elapsed, Runnable onRestart, Runnable onMenu) {
        StackPane center = (StackPane) getCenter(); // get the center StackPane
        center.getChildren().removeIf(n -> "popup".equals(n.getId())); // remove any old winner box

        Label title = new Label((winner != null ? winner.getName() : "No Winner") + " Wins!"); // winner text
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #facc15;"); // big bold yellow text
        Label time = new Label(String.format("Time: %.2f s", elapsed)); // race time text
        time.setStyle("-fx-font-size: 16px; -fx-text-fill: white;"); // white text

        Button restart = new Button("Play Again"); // button to play again
        // When clicked: remove this box and run onRestart
        restart.setOnAction(e -> { center.getChildren().removeIf(n -> "popup".equals(n.getId())); if (onRestart != null) onRestart.run(); });
        Button menu = new Button("Back to Menu"); // button to go back to menu
        // When clicked: remove this box and run onMenu
        menu.setOnAction(e -> { center.getChildren().removeIf(n -> "popup".equals(n.getId())); if (onMenu != null) onMenu.run(); });

        VBox box = new VBox(16, title, time, new HBox(14, restart, menu)); // put title, time, and buttons inside one box
        box.setId("popup"); // tag it as "popup" so we can remove it later
        box.setAlignment(Pos.CENTER); // center everything inside the box
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE); // keep the box small instead of stretching full screen
        box.setPadding(new Insets(28, 40, 28, 40)); // add space inside the box
        // Dark box with rounded corners and a yellow border
        box.setStyle("-fx-background-color: rgba(17,24,39,0.94); -fx-background-radius: 12; -fx-border-color: #facc15; -fx-border-width: 2; -fx-border-radius: 12;");
        center.getChildren().add(box); // show the winner box on the screen
    }

    /**
     * Makes a styled text box for the top bar.
     */
    private static Label hudLabel(String border) {
        Label l = new Label(); // create a new empty label
        // White bold text on dark background with rounded colored border
        l.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #f9fafb; -fx-background-color: #111827; -fx-padding: 8 14; -fx-background-radius: 8; -fx-border-color: " + border + "; -fx-border-width: 1.5; -fx-border-radius: 8;");
        return l; // return the styled label
    }

    /**
     * Makes a colored rectangle at (x, y) with width w and height h.
     */
    private static Rectangle rect(double x, double y, double w, double h, String color) {
        Rectangle r = new Rectangle(x, y, w, h); // create rectangle at (x, y) with size w x h
        r.setFill(Color.web(color)); // fill it with the given color
        return r; // return the rectangle
    }
}
