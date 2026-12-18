import javafx.animation.AnimationTimer; // runs our code every frame (about 60 times a second)
import javafx.scene.input.KeyCode; // represents a keyboard button

import java.util.HashSet; // a set that stores keys without duplicates
import java.util.List; // a list of cars
import java.util.Set; // interface for the set of keys

/**
 * Controls the race: reads keys, moves cars, checks car-vs-car hits, plays sounds, and updates the screen.
 */
public class RaceController {

    private static final double RADIUS = 18;        // hit size used to check if two cars touch
    private static final double STEER_RATE = 4;     // how fast the car turns (bigger = faster turn)
    private static final double COAST_DRAG = 1.5;   // how fast the car slows down when you let go of gas

    private final Race race; // holds the race rules, players, and track
    private final RaceScreen raceScreen; // draws everything on the screen
    private final Runnable onRestart; // what to do when "Play Again" is clicked
    private final Runnable onMenu; // what to do when "Back to Menu" is clicked

    private AnimationTimer gameLoop; // the loop that updates the game every frame
    private final Set<KeyCode> pressedKeys = new HashSet<>(); // all keys currently held down
    private double countdownSeconds = 3; // counts down 3, 2, 1 before the race starts
    private boolean raceStarted = false; // false during countdown, true once "GO!" appears

    private final double[] steer = new double[2];   // turning amount (-1 left to +1 right) for each player
    private final SoundManager soundManager = new SoundManager(); // plays car sounds (engine, brake, horn, etc.)
    private final double[] prevBoostTimer = new double[2]; // old boost timer so we know when a car hits a new boost
    private final double[] prevSlipTimer = new double[2]; // old slip timer so we know when a car hits new oil
    private final boolean[] wasBraking = new boolean[2]; // stops brake sound from restarting every frame
    private boolean[] prevObjectActive; // remembers which objects were active so we know when an obstacle is hit

    /**
     * Connects Race and RaceScreen, and draws the starting track and cars.
     */
    public RaceController(Race race, RaceScreen raceScreen, Runnable onRestart, Runnable onMenu) {
        this.race = race; // save race
        this.raceScreen = raceScreen; // save raceScreen
        this.onRestart = onRestart; // save restart action
        this.onMenu = onMenu; // save menu action

        raceScreen.drawTrack(race.getTrack()); // draw the track at the start
        raceScreen.drawVehicles(vehicles()); // draw both cars at the start line
        raceScreen.updateHUD(race); // show starting speed, laps, and timer
    }

    /**
     * Returns a list with Player 1's car and Player 2's car.
     */
    private List<Vehicle> vehicles() {
        return List.of(race.getPlayer1().getVehicle(), race.getPlayer2().getVehicle()); // put both cars in a list
    }

    // ---------- countdown + loop ----------

    /**
     * Resets timers and starts the 3, 2, 1 countdown.
     */
    public void startCountdown() {
        countdownSeconds = 3; // start at 3 seconds
        raceStarted = false; // cars cannot drive yet
        pressedKeys.clear(); // clear any old held keys
        for (int i = 0; i < 2; i++) { // reset sound tracking for both players
            prevBoostTimer[i] = 0; // reset old boost timer
            prevSlipTimer[i] = 0; // reset old slip timer
            wasBraking[i] = false; // reset braking flag
        }
        List<TrackObject> objs = race.getTrack().getTrackObjects(); // get all objects on the track
        prevObjectActive = new boolean[objs.size()]; // make an array to remember each object's state
        for (int i = 0; i < objs.size(); i++) { // loop through all objects
            prevObjectActive[i] = objs.get(i).isActive(); // save whether each object is active right now
        }
        startLoop(); // start the game loop
    }

    /**
     * Starts the frame-by-frame game loop.
     */
    public void startLoop() {
        stopLoop(); // stop any old loop first so two never run at the same time
        gameLoop = new AnimationTimer() { // create a new JavaFX frame timer
            private long last = 0; // saves the time of the previous frame

            @Override
            public void handle(long now) { // runs every frame
                if (last != 0) { // skip the very first frame because we have no "last" time yet
                    double dt = Math.min((now - last) / 1e9, 0.05); // seconds since last frame (max 0.05s so lag does not jump cars)
                    if (raceStarted) { // if countdown is over
                        updateGame(dt); // run normal race frame
                    } else { // if still counting down
                        tickCountdown(dt); // run countdown frame
                    }
                }
                last = now; // save this frame's time for the next frame
            }
        };
        gameLoop.start(); // start the timer
    }

    /**
     * Stops the game loop and turns off all car sounds.
     */
    public void stopLoop() {
        if (gameLoop != null) { // if a loop is running
            gameLoop.stop(); // stop the timer
            gameLoop = null; // clear it
        }
        soundManager.stopAll(); // stop all sound effects
    }

    /**
     * Counts down 3, 2, 1, then shows "GO!" and starts the race.
     */
    private void tickCountdown(double dt) {
        countdownSeconds -= dt; // subtract frame time from countdown
        if (countdownSeconds > 0) { // if time is still left
            raceScreen.showCountdown(String.valueOf((int) Math.ceil(countdownSeconds))); // show 3, 2, or 1
        } else { // countdown hit 0
            raceScreen.showCountdown("GO!"); // show "GO!"
            raceStarted = true; // allow cars to move now
            race.start(); // start the race timer and rules
        }
    }

    // ---------- input ----------

    /**
     * Runs when a key is pressed: saves the key and plays horn if 'H' is pressed.
     */
    public void handleKeyPressed(KeyCode code) {
        pressedKeys.add(code); // add this key to the held-down set
        if (code == KeyCode.H && !race.isFinished()) { // if 'H' is pressed and race is not over
            soundManager.startHorn(); // play the horn sound
        }
    }

    /**
     * Runs when a key is let go: removes the key and stops horn if 'H' was let go.
     */
    public void handleKeyReleased(KeyCode code) {
        pressedKeys.remove(code); // remove this key from the held-down set
        if (code == KeyCode.H) { // if 'H' was let go
            soundManager.stopHorn(); // stop the horn sound
        }
    }

    /**
     * Reads one player's held keys and turns, speeds up, or slows down their car.
     */
    private void drive(int i, Vehicle v, double dt,
            KeyCode up, KeyCode down, KeyCode left, KeyCode right) {
        // Target is +1 if right key is held, -1 if left key is held, 0 if neither
        double target = (pressedKeys.contains(right) ? 1 : 0) - (pressedKeys.contains(left) ? 1 : 0);

        double step = STEER_RATE * dt; // max steering change allowed in this frame
        steer[i] += Math.max(-step, Math.min(step, target - steer[i])); // move steering smoothly toward target

        if (steer[i] > 0) { // if steering is positive
            v.steerRight(dt * steer[i]); // turn the car right
        }
        if (steer[i] < 0) { // if steering is negative
            v.steerLeft(dt * -steer[i]); // turn the car left
        }
        boolean gas   = pressedKeys.contains(up); // true if gas key is held
        boolean brake = pressedKeys.contains(down); // true if brake/reverse key is held

        if (gas && !brake) { // if only gas is held
            v.accelerate(dt); // speed up the car
            wasBraking[i] = false; // not braking anymore
        } else if (brake && !gas) { // if only brake is held
            if (v.getSpeed() > 35 && !wasBraking[i]) { // if going fast and just started braking
                soundManager.playBrake(); // play the brake skid sound once
                wasBraking[i] = true; // remember we already played it
            }
            v.brake(dt); // slow down or go backward
            if (v.getSpeed() <= 15) { // if car is almost stopped
                wasBraking[i] = false; // allow brake sound again later
            }
        } else { // if neither gas nor brake is held
            wasBraking[i] = false; // not braking
            v.setSpeed(v.getSpeed() * Math.max(0, 1 - COAST_DRAG * dt)); // slow down slowly on its own
        }
    }

    // ---------- game update ----------

    /**
     * Runs every frame during the race: moves cars, checks hits, updates sounds, and redraws.
     */
    private void updateGame(double dt) {
        List<Vehicle> vs = vehicles(); // get both cars

        drive(0, vs.get(0), dt, KeyCode.W, KeyCode.S, KeyCode.A, KeyCode.D); // drive Player 1 with W, A, S, D
        drive(1, vs.get(1), dt, KeyCode.UP, KeyCode.DOWN, KeyCode.LEFT, KeyCode.RIGHT); // drive Player 2 with Arrow keys

        checkCollisions(); // check if the two cars bumped into each other
        race.update(dt); // move cars, check walls, objects, checkpoints, and laps
        updateSounds(vs, dt); // update engine volume and play hit/boost/oil sounds

        countdownSeconds -= dt; // keep counting down after 0
        if (countdownSeconds < -1) { // after 1 second of showing "GO!"
            raceScreen.showCountdown(""); // hide "GO!"
        }

        raceScreen.drawVehicles(vs); // draw cars in their new places
        raceScreen.updateHUD(race); // update top bar text and track objects
        checkWinner(); // check if someone won the race
    }

    /**
     * Updates engine sounds and plays boost, oil, and obstacle hit sounds.
     */
    private void updateSounds(List<Vehicle> vs, double dt) {
        double carRatio = 0; // loudest car speed ratio (0 to 1)
        double bikeRatio = 0; // loudest bike speed ratio (0 to 1)
        double truckRatio = 0; // loudest truck speed ratio (0 to 1)
        boolean truckReversing = false; // true if any truck is going backward

        for (int i = 0; i < vs.size(); i++) { // loop through both vehicles
            Vehicle v = vs.get(i); // get current vehicle
            double spd = v.getSpeed(); // get its current speed
            double ratio = Math.min(1.0, Math.abs(spd) / Math.max(1.0, v.getMaxSpeed())); // speed as 0.0 to 1.0

            if (v instanceof Truck) { // if this vehicle is a Truck
                if (spd > 5) { // if moving forward
                    truckRatio = Math.max(truckRatio, ratio); // keep loudest truck speed
                } else if (spd < -2) { // if going backward
                    truckReversing = true; // turn on reverse beep sound
                }
            } else if (v instanceof Bike) { // if this vehicle is a Bike
                if (Math.abs(spd) > 5) { // if moving
                    bikeRatio = Math.max(bikeRatio, ratio); // keep loudest bike speed
                }
            } else { // otherwise it is a SportsCar
                if (Math.abs(spd) > 5) { // if moving
                    carRatio = Math.max(carRatio, ratio); // keep loudest car speed
                }
            }

            double boost = v.getBoostTimer(); // get current boost timer
            if (boost > prevBoostTimer[i] + 0.05) { // if boost timer just jumped up
                soundManager.playBoost(); // play boost sound
            }
            prevBoostTimer[i] = boost; // save boost timer for next frame

            double slip = v.getSlipTimer(); // get current oil slip timer
            if (slip > prevSlipTimer[i] + 0.05) { // if slip timer just jumped up
                soundManager.playOilSlip(); // play oil slip sound
            }
            prevSlipTimer[i] = slip; // save slip timer for next frame
        }

        if (prevObjectActive != null) { // check if any obstacle was just hit
            List<TrackObject> objs = race.getTrack().getTrackObjects(); // get all track objects
            for (int i = 0; i < objs.size() && i < prevObjectActive.length; i++) { // loop through each object
                boolean nowActive = objs.get(i).isActive(); // is it still active now?
                if (prevObjectActive[i] && !nowActive && "OBSTACLE".equals(objs.get(i).getKind())) { // if an obstacle just got turned off
                    soundManager.playObstacleHit(); // play obstacle hit sound
                }
                prevObjectActive[i] = nowActive; // save state for next frame
            }
        }

        soundManager.updateEngineSounds(dt, carRatio, bikeRatio, truckRatio, truckReversing); // update all engine sounds
    }

    /**
     * Checks if the two cars bumped into each other and pushes them apart.
     */
    private void checkCollisions() {
        List<Vehicle> vs = vehicles(); // get both cars
        Vehicle a = vs.get(0), b = vs.get(1); // car A (Player 1) and car B (Player 2)
        double dx = b.getX() - a.getX(); // X distance from A to B
        double dy = b.getY() - a.getY(); // Y distance from A to B
        double dist = Math.hypot(dx, dy); // straight-line distance between A and B

        if (dist < 2 * RADIUS) { // if the two cars are overlapping (touching)
            double nx; // X direction to push them apart
            double ny; // Y direction to push them apart
            if (dist > 0) { // if they are not on the exact same pixel
                nx = dx / dist; // unit X direction
                ny = dy / dist; // unit Y direction
            } else { // if they are on the exact same pixel
                nx = 1; // push sideways as a backup
                ny = 0;
            }

            double overlap = 2 * RADIUS - dist + 2; // total distance we need to push them apart
            double half = overlap / 2; // half distance for each car

            Track track = race.getTrack(); // get the track so we can check for walls
            boolean aFree = !track.isOffTrackOrWall(a.getX() - nx * half, a.getY() - ny * half); // true if pushing A won't hit a wall
            boolean bFree = !track.isOffTrackOrWall(b.getX() + nx * half, b.getY() + ny * half); // true if pushing B won't hit a wall

            if (aFree) { // if car A has room to move back
                double pushA;
                if (bFree) {
                    pushA = half; // both can move: push A half way
                } else {
                    pushA = overlap; // B is blocked by a wall: push A the full way
                }
                a.setPosition(a.getX() - nx * pushA, a.getY() - ny * pushA); // move A away from B
            }
            if (bFree) { // if car B has room to move forward
                double pushB;
                if (aFree) {
                    pushB = half; // both can move: push B half way
                } else {
                    pushB = overlap; // A is blocked by a wall: push B the full way
                }
                b.setPosition(b.getX() + nx * pushB, b.getY() + ny * pushB); // move B away from A
            }

            a.setSpeed(-a.getSpeed() * 0.5); // bounce car A backward at half speed
            b.setSpeed(-b.getSpeed() * 0.5); // bounce car B backward at half speed
            a.onCollision(); // apply car A's collision penalty
            b.onCollision(); // apply car B's collision penalty
            soundManager.playObstacleHit(); // play bump sound
        }
    }

    /**
     * Checks if someone finished the race; if so, stops the game and shows the winner box.
     */
    private void checkWinner() {
        if (race.isFinished() && race.getWinner() != null) { // if the race is over and we have a winner
            stopLoop(); // stop the loop and all sounds
            pressedKeys.clear(); // clear any held keys
            raceScreen.showWinnerPopup(race.getWinner(), race.getElapsedTime(), onRestart, onMenu); // show the winner popup
        }
    }
}
