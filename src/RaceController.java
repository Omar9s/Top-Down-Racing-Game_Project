import javafx.animation.AnimationTimer;
import javafx.scene.input.KeyCode;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Needs Race.getPlayer1(), getPlayer2(), getTrack()
public class RaceController {

    private static final double RADIUS = 15;        // vehicle / object hit radius
    private static final double STEER_RATE = 4;     // bigger = snappier turning

    private final Race race;
    private final RaceScreen raceScreen;
    private final Runnable onRestart;
    private final Runnable onMenu;

    private AnimationTimer gameLoop;
    private final Set<KeyCode> pressedKeys = new HashSet<>();
    private double countdownSeconds = 3;
    private boolean raceStarted = false;

    private final double[] steer = new double[2];   // -1 (left) .. 1 (right), per player
    private final double[] prevX = new double[2];
    private final double[] prevY = new double[2];

    public RaceController(Race race, RaceScreen raceScreen, Runnable onRestart, Runnable onMenu) {
        this.race = race;
        this.raceScreen = raceScreen;
        this.onRestart = onRestart;
        this.onMenu = onMenu;

        raceScreen.drawTrack(race.getTrack());
        raceScreen.drawVehicles(vehicles());
        raceScreen.updateHUD(race);
    }

    private List<Vehicle> vehicles() {
        return List.of(race.getPlayer1().getVehicle(), race.getPlayer2().getVehicle());
    }

    // ---------- countdown + loop ----------

    public void startCountdown() {
        countdownSeconds = 3;
        raceStarted = false;
        pressedKeys.clear();
        startLoop();
    }

    public void startLoop() {
        stopLoop();
        gameLoop = new AnimationTimer() {
            private long last = 0;

            @Override
            public void handle(long now) {
                if (last != 0) {
                    double dt = Math.min((now - last) / 1e9, 0.05);
                    if (raceStarted) updateGame(dt); else tickCountdown(dt);
                }
                last = now;
            }
        };
        gameLoop.start();
    }

    public void stopLoop() {
        if (gameLoop != null) {
            gameLoop.stop();
            gameLoop = null;
        }
    }

    private void tickCountdown(double dt) {
        countdownSeconds -= dt;
        if (countdownSeconds > 0) {
            raceScreen.showCountdown(String.valueOf((int) Math.ceil(countdownSeconds)));
        } else {
            raceScreen.showCountdown("GO!");
            raceStarted = true;
            race.start();
        }
    }
    
