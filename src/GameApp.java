/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author pc
 */
import javafx.application.Application; // needed to start a JavaFX program
import javafx.scene.Scene; // holds everything we see inside the window
import javafx.scene.control.Button; // a button we can click
import javafx.scene.input.KeyEvent; // tells us when a key is pressed
import javafx.scene.layout.HBox; // puts things side by side in a row
import javafx.stage.Stage; // the window on the screen

/**
 * The main class that starts the game.
 * Shows the menu first, then starts the race when you click "Start Race".
 */
public class GameApp extends Application {

    // Size of the track (Track and RaceScreen must use the same numbers)
    private static final double WIDTH = 1000;
    private static final double HEIGHT = 700;
    // Extra space at the top for the score and timer bar
    private static final double HUD_HEIGHT = 60;

    private Scene scene; // what is inside the window right now
    private SelectionScreen menu; // the first screen (choose cars and laps)
    private RaceController controller; // runs the race and controls the cars
    private final AudioPlayer audioPlayer = new AudioPlayer(); // plays music with keys 1, 2, 3 and stops with 0

    /**
     * Runs automatically when the game opens.
     */
    @Override
    public void start(Stage stage) {
        menu = new SelectionScreen(); // make the menu screen
        menu.setOnStartRace(() -> startRace()); // when "Start Race" is clicked, run startRace()

        // Make the window content with the menu inside
        scene = new Scene(menu.getRoot(), WIDTH, HEIGHT + HUD_HEIGHT);
        // Check keys 1, 2, 3, 0 for music anywhere in the window (works in menu and race)
        scene.addEventHandler(KeyEvent.KEY_PRESSED, e -> audioPlayer.handleKey(e.getCode()));

        stage.setTitle("Top-Down Racing"); // title at the top of the window
        stage.setScene(scene); // put the scene inside the window
        stage.setResizable(false); // do not let the user change the window size
        stage.show(); // show the window on screen
    }

    /**
     * Makes a new race with the players' choices and shows the race screen.
     */
    private void startRace() {
        stopController(); // stop any old race first so two races never run together

        // Make the two cars from the names the players picked
        Vehicle vehicle1 = createVehicle(menu.getSelectedVehicle1());
        Vehicle vehicle2 = createVehicle(menu.getSelectedVehicle2());
        int laps = menu.getSelectedLaps(); // get how many laps the players picked

        Track track = new Track(WIDTH, HEIGHT); // make the track
        Race race = new Race("Player 1", vehicle1, "Player 2", vehicle2, track, laps); // make the race rules
        RaceScreen raceScreen = new RaceScreen(WIDTH, HEIGHT); // make the race drawing screen

        Button menuBtn = new Button("Menu"); // make a "Menu" button
        menuBtn.setFocusTraversable(false); // keep keyboard on the cars, not on this button
        menuBtn.setOnAction(e -> showMenu()); // go back to the menu when clicked
        ((HBox) raceScreen.getTop()).getChildren().add(menuBtn); // put the Menu button in the top bar

        // Make the controller, and tell it: run startRace() for "Play Again", and showMenu() for "Back to Menu"
        controller = new RaceController(race, raceScreen, () -> startRace(), () -> showMenu());

        scene.setRoot(raceScreen); // change the screen from the menu to the race
        scene.setOnKeyPressed(e -> controller.handleKeyPressed(e.getCode())); // tell controller when a key is pressed
        scene.setOnKeyReleased(e -> controller.handleKeyReleased(e.getCode())); // tell controller when a key is let go

        controller.startCountdown(); // start the 3, 2, 1, GO! countdown
    }

    /**
     * Stops the race and goes back to the menu screen.
     */
    private void showMenu() {
        stopController(); // stop the race and all car sounds
        scene.setOnKeyPressed(null); // stop checking driving keys in the menu
        scene.setOnKeyReleased(null); // stop checking driving keys in the menu
        scene.setRoot(menu.getRoot()); // show the same menu again (keeps old choices)
    }

    /**
     * Stops the current race if one is running.
     */
    private void stopController() {
        if (controller != null) { // only stop if a race is running
            controller.stopLoop(); // stop the race loop and sounds
            controller = null; // forget the old controller
        }
    }

    /**
     * Turns the vehicle name text into a real car, truck, or bike.
     */
    private static Vehicle createVehicle(String vehicleType) {
        if (vehicleType == null) {
            return new SportsCar(); // if nothing was picked, use SportsCar
        }
        switch (vehicleType) {
            case "Truck":
                return new Truck(); // make a Truck
            case "Bike":
                return new Bike(); // make a Bike
            case "Sports Car":
            case "SportsCar":
            default:
                return new SportsCar(); // make a SportsCar
        }
    }

    /**
     * Runs automatically when you close the game window.
     */
    @Override
    public void stop() {
        stopController(); // stop the race and car sounds
        audioPlayer.stop(); // stop the music when the window closes
    }

    /**
     * The very first method that runs when you open the program.
     */
    public static void main(String[] args) {
        launch(args); // starts JavaFX, then calls start()
    }
}
