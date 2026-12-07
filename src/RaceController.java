
import javafx.animation.AnimationTimer;
import javafx.scene.input.KeyCode;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Needs Race.getPlayer1(), getPlayer2(), getTrack()
public class RaceController {

    private static final double RADIUS = 18;        // vehicle / object hit radius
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
    private final SoundManager soundManager = new SoundManager();
    private final double[] prevBoostTimer = new double[2];
    private final double[] prevSlipTimer = new double[2];
    private final boolean[] wasBraking = new boolean[2];
    private boolean[] prevObjectActive;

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
        for (int i = 0; i < 2; i++) {
            prevBoostTimer[i] = 0;
            prevSlipTimer[i] = 0;
            wasBraking[i] = false;
        }
        List<TrackObject> objs = race.getTrack().getTrackObjects();
        prevObjectActive = new boolean[objs.size()];
        for (int i = 0; i < objs.size(); i++) {
            prevObjectActive[i] = objs.get(i).isActive();
        }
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
        soundManager.stopAll();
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
        if (code == KeyCode.H && !race.isFinished()) {
            soundManager.startHorn();
        }
    }

    public void handleKeyReleased(KeyCode code) {
        pressedKeys.remove(code);
        if (code == KeyCode.H) {
            soundManager.stopHorn();
        }
    }

    private void drive(int i, Vehicle v, double dt,
            KeyCode up, KeyCode down, KeyCode left, KeyCode right) {
        double target = (pressedKeys.contains(right) ? 1 : 0) - (pressedKeys.contains(left) ? 1 : 0);

        // move steering gradually toward the target (smooth turning)
        double step = STEER_RATE * dt;
        steer[i] += Math.max(-step, Math.min(step, target - steer[i]));

        if (pressedKeys.contains(left) && pressedKeys.contains(right)) {
            race.unstick(v);   // both steer keys held: push the car out of the wall
        }
        if (steer[i] > 0) {
            v.steerRight(dt * steer[i]);
        }
        if (steer[i] < 0) {
            v.steerLeft(dt * -steer[i]);
        }
        boolean gas = pressedKeys.contains(up);
        boolean brake = pressedKeys.contains(down);

        if (gas && !brake) {
            v.accelerate(dt);
            wasBraking[i] = false;
        } else if (brake && !gas) {
            if (v.getSpeed() > 35 && !wasBraking[i]) {
                soundManager.playBrake();
                wasBraking[i] = true;
            }
            v.brake(dt);
            if (v.getSpeed() <= 15) {
                wasBraking[i] = false;
            }
        } else {
            wasBraking[i] = false;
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
        updateSounds(vs, dt);

        // hide "GO!" after about a second
        countdownSeconds -= dt;
        if (countdownSeconds < -1) {
            raceScreen.showCountdown("");
        }

        raceScreen.drawVehicles(vs);
        raceScreen.updateHUD(race);
        checkWinner();
    }

    private void updateSounds(List<Vehicle> vs, double dt) {
        double carRatio = 0;
        double bikeRatio = 0;
        double truckRatio = 0;
        boolean truckReversing = false;

        for (int i = 0; i < vs.size(); i++) {
            Vehicle v = vs.get(i);
            double spd = v.getSpeed();
            double ratio = Math.min(1.0, Math.abs(spd) / Math.max(1.0, v.getMaxSpeed()));

            if (v instanceof Truck) {
                if (spd > 5) {
                    truckRatio = Math.max(truckRatio, ratio);
                } else if (spd < -2) {
                    truckReversing = true;
                }
            } else if (v instanceof Bike) {
                if (Math.abs(spd) > 5) {
                    bikeRatio = Math.max(bikeRatio, ratio);
                }
            } else {
                if (Math.abs(spd) > 5) {
                    carRatio = Math.max(carRatio, ratio);
                }
            }

            double boost = v.getBoostTimer();
            if (boost > prevBoostTimer[i] + 0.05) {
                soundManager.playBoost();
            }
            prevBoostTimer[i] = boost;

            double slip = v.getSlipTimer();
            if (slip > prevSlipTimer[i] + 0.05) {
                soundManager.playOilSlip();
            }
            prevSlipTimer[i] = slip;
        }

        if (prevObjectActive != null) {
            List<TrackObject> objs = race.getTrack().getTrackObjects();
            for (int i = 0; i < objs.size() && i < prevObjectActive.length; i++) {
                boolean nowActive = objs.get(i).isActive();
                if (prevObjectActive[i] && !nowActive && "OBSTACLE".equals(objs.get(i).getKind())) {
                    soundManager.playObstacleHit();
                }
                prevObjectActive[i] = nowActive;
            }
        }

        soundManager.updateEngineSounds(dt, carRatio, bikeRatio, truckRatio, truckReversing);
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
            soundManager.playObstacleHit();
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
