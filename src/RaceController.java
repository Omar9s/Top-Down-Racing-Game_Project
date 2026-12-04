
import javafx.animation.AnimationTimer;
import javafx.scene.input.KeyCode;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Needs Race.getPlayer1(), getPlayer2(), getTrack()
public class RaceController {

    private static final double RADIUS = 15;        // vehicle / object hit radius
    private static final double STEER_RATE = 4;     // bigger = snappier turning
    private static final double COAST_DRAG = 1.5;   // bigger = slows down faster when you let go

    private final Race race;
    private final RaceScreen raceScreen;
    private final Runnable onRestart;
    private final Runnable onMenu;

    private AnimationTimer gameLoop;
    private final Set<KeyCode> pressedKeys = new HashSet<>();
    private double countdownSeconds = 3;
    private boolean raceStarted = false;

    private final double[] steer = new double[2];   // -1 (left) .. 1 (right), per player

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
                    if (raceStarted) {
                        updateGame(dt);
                    } else {
                        tickCountdown(dt);
                    }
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

// ---------- input ----------
    public void handleKeyPressed(KeyCode code) {
        pressedKeys.add(code);
    }

    public void handleKeyReleased(KeyCode code) {
        pressedKeys.remove(code);
    }

    private void drive(int i, Vehicle v, double dt,
            KeyCode up, KeyCode down, KeyCode left, KeyCode right) {
        double target = (pressedKeys.contains(right) ? 1 : 0) - (pressedKeys.contains(left) ? 1 : 0);

        // move steering gradually toward the target (smooth turning)
        double step = STEER_RATE * dt;
        steer[i] += Math.max(-step, Math.min(step, target - steer[i]));
        
        if (steer[i] > 0) {
            v.steerRight(dt * steer[i]);
        }
        if (steer[i] < 0) {
            v.steerLeft(dt * -steer[i]);
        }
        boolean gas   = pressedKeys.contains(up);
        boolean brake = pressedKeys.contains(down);

        if (gas && !brake) {
            v.accelerate(dt);
        } else if (brake && !gas) {
            v.brake(dt);
        } else {
            // nothing pressed: slow down gradually
            v.setSpeed(v.getSpeed() * Math.max(0, 1 - COAST_DRAG * dt));
        }
        
    }

    // ---------- game update ----------
    private void updateGame(double dt) {
        List<Vehicle> vs = vehicles();

        drive(0, vs.get(0), dt, KeyCode.W, KeyCode.S, KeyCode.A, KeyCode.D);
        drive(1, vs.get(1), dt, KeyCode.UP, KeyCode.DOWN, KeyCode.LEFT, KeyCode.RIGHT);


        checkCollisions();
        race.update(dt);

        // hide "GO!" after about a second
        countdownSeconds -= dt;
        if (countdownSeconds < -1) {
            raceScreen.showCountdown("");
        }

        raceScreen.drawVehicles(vs);
        raceScreen.updateHUD(race);
        checkWinner();
    }

  
    private void checkCollisions() {
        // walls and track objects are handled inside Race.update; only car vs car is here
        List<Vehicle> vs = vehicles();
        Vehicle a = vs.get(0), b = vs.get(1);
        double dx = b.getX() - a.getX();
        double dy = b.getY() - a.getY();
        double dist = Math.hypot(dx, dy);

        if (dist < 2 * RADIUS) {
            double nx;
            double ny;
            if (dist > 0) {
                nx = dx / dist;
                ny = dy / dist;
            } else {
                nx = 1;
                ny = 0;
            }

            double overlap = 2 * RADIUS - dist + 2;
            double half = overlap / 2;

            Track track = race.getTrack();
            boolean aFree = !track.isOffTrackOrWall(a.getX() - nx * half, a.getY() - ny * half);
            boolean bFree = !track.isOffTrackOrWall(b.getX() + nx * half, b.getY() + ny * half);

            if (aFree) {
                double pushA;
                if (bFree) {
                    pushA = half;
                } else {
                    pushA = overlap;
                }
                a.setPosition(a.getX() - nx * pushA, a.getY() - ny * pushA);
            }
            if (bFree) {
                double pushB;
                if (aFree) {
                    pushB = half;
                } else {
                    pushB = overlap;
                }
                b.setPosition(b.getX() + nx * pushB, b.getY() + ny * pushB);
            }

            a.setSpeed(-a.getSpeed() * 0.5); // bounce off each other
            b.setSpeed(-b.getSpeed() * 0.5);
            a.onCollision();
            b.onCollision();
        }
    }
    

    private void checkWinner() {
        if (race.isFinished() && race.getWinner() != null) {
            stopLoop();
            pressedKeys.clear();
            raceScreen.showWinnerPopup(race.getWinner(), race.getElapsedTime(), onRestart, onMenu);
        }
    }
}
