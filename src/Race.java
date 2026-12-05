
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author pc
 */
public class Race {

    private final Player player1;
    private final Player player2;
    private final Track track;
    private final int requiredLaps;
    private double elapsedTime;
    private boolean finished;
    private Player winner;
    private boolean started;

    public Race(String name1, Vehicle vehicle1, String name2, Vehicle vehicle2,
                Track track, int requiredLaps) {
        this.player1 = new Player(name1, vehicle1);
        this.player2 = new Player(name2, vehicle2);
        this.track = track;
        this.requiredLaps = requiredLaps;
        placeAtStart(vehicle1, 0);
        placeAtStart(vehicle2, 1);
    }

    private void placeAtStart(Vehicle vehicle, int slot) {
        vehicle.setPosition(track.getStartX(slot), track.getStartY(slot));
    }

    public void start() {
        started = true;
    }

    public void update(double dt) {
        if (!isRunning()) {
            return;
        }
        elapsedTime += dt;
        updatePlayer(player1, dt);
        if (!finished) {
            updatePlayer(player2, dt);
        }
    }

    private void updatePlayer(Player player, double dt) {
        Vehicle vehicle = player.getVehicle();

        double prevX = vehicle.getX();
        double prevY = vehicle.getY();

        vehicle.updateEffects(dt);
        vehicle.move(dt);

        if (track.isOffTrackOrWall(vehicle.getX(), vehicle.getY())) {
            vehicle.setPosition(prevX, prevY);
            vehicle.setSpeed(vehicle.getSpeed() * 0.5); // slow down when hitting wall
        }

        applyTrackObjects(vehicle);

        double x = vehicle.getX();
        double y = vehicle.getY();
        int total = track.getCheckpoints().size();

        for (int i = 0; i < total; i++) {
            Checkpoint cp = track.getCheckpoints().get(i);
             if (cp.crossedBy(prevX, prevY, x, y)) {
                player.updateCheckpointProgress(cp, total);
            }
        }

        if (track.isFinishLineCrossed(prevX, prevY, x, y)) {
            player.tryCompleteLap(total, requiredLaps);
        }

        if (player.isFinished()) {
            winner = player;
            finished = true;
        }
    }

    private void applyTrackObjects(Vehicle vehicle) {
        for (int i = 0; i < track.getTrackObjects().size(); i++) {
            TrackObject object = track.getTrackObjects().get(i);
            if (object.isActive() && object.isTouching(vehicle)) {
                object.applyEffect(vehicle);
            }
        }
    }

    public boolean isRunning() {
        return started && !finished;
    }

    public Player getWinner() {
        return winner;
    }

    public double getElapsedTime() {
        return elapsedTime;
    }

    public boolean isFinished() {
        return finished;
    }

    public Player getPlayer1() {
        return player1;
    }

    public Player getPlayer2() {
        return player2;
    }

    public Track getTrack() {
        return track;
    }

    public int getRequiredLaps() {
        return requiredLaps;
    }
}
