/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author pc
 */
import javafx.application.Application; 
import javafx.scene.Scene; //a scene holds everything displayed inside the window 
import javafx.scene.control.Button; //Button for menu
import javafx.scene.input.KeyEvent; //needed to listen for keyboard presses anywhere in the window
import javafx.scene.layout.HBox; //HBox for menu
import javafx.stage.Stage; //the window the user sees

/**
 * Entry point of the game.
 * Shows the SelectionScreen first, then builds the Race + RaceScreen + RaceController
 * when the player presses "Start Race".
 */
public class GameApp extends Application {

    // the arena size: Track and RaceScreen must be built with the same numbers
    private static final double WIDTH = 1000;
    private static final double HEIGHT = 700;
    // extra height for the HUD bar that RaceScreen puts on top of the arena
    private static final double HUD_HEIGHT = 60;

    private Scene scene;
    private SelectionScreen menu;
    private RaceController controller;
    private final AudioPlayer audioPlayer = new AudioPlayer(); //our music player for keys 1-3 (play) and 0 (stop)

    @Override //from application
    public void start(Stage stage) {
        menu = new SelectionScreen();
        menu.setOnStartRace(() -> startRace());

        scene = new Scene(menu.getRoot(), WIDTH, HEIGHT + HUD_HEIGHT); //getroot -> get screen's content
        // Listen for key presses on the whole window (addEventHandler so it works in both menu and race without replacing driving keys)
        scene.addEventHandler(KeyEvent.KEY_PRESSED, e -> audioPlayer.handleKey(e.getCode()));
        
        //for the window
        stage.setTitle("Top-Down Racing"); //game name
        stage.setScene(scene); //put the scene inside the window
        stage.setResizable(false); //prevent enlargement to keep size fixed
        stage.show(); //let the window appears
    }

    private void startRace() {
        stopController(); //stop any previous race so two never run at once

        Vehicle vehicle1 = createVehicle(menu.getSelectedVehicle1()); //convert the chosen vehicle name (text) into a vehicle object
        Vehicle vehicle2 = createVehicle(menu.getSelectedVehicle2());
        int laps = menu.getSelectedLaps(); //number of turns

        Track track = new Track(WIDTH, HEIGHT); //race needs the track, so create the track first
        Race race = new Race("Player 1", vehicle1, "Player 2", vehicle2, track, laps);
        RaceScreen raceScreen = new RaceScreen(WIDTH, HEIGHT);
        Button menuBtn = new Button("Menu"); //create Menu button
        menuBtn.setFocusTraversable(false); //keep keyboard focus on the game so arrow keys work
        menuBtn.setOnAction(e -> showMenu()); //return to menu when clicked
        ((HBox) raceScreen.getTop()).getChildren().add(menuBtn); //add Menu button to the top bar

        controller = new RaceController(race, raceScreen, () -> startRace(), () -> showMenu()); //start race to play again (restart), show menu for back to menu

        scene.setRoot(raceScreen);
        scene.setOnKeyPressed(e -> controller.handleKeyPressed(e.getCode())); //for keyboard
        scene.setOnKeyReleased(e -> controller.handleKeyReleased(e.getCode()));

        controller.startCountdown();
    }

    private void showMenu() { //to return to menu
        stopController();
        scene.setOnKeyPressed(null);
        scene.setOnKeyReleased(null);
        scene.setRoot(menu.getRoot()); //return to menu not a new screen (same menu , same player's choices)
    }

    private void stopController() {
        if (controller != null) {
            controller.stopLoop();
            controller = null;
        }
    }

    private static Vehicle createVehicle(String vehicleType) {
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

    @Override
    public void stop() { //when we close window
        stopController();
        audioPlayer.stop(); //stop the music when the game window closes
    }

    public static void main(String[] args) {
        launch(args); //runs java, calls start()
    }
}