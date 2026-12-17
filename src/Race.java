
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
        double prevHeading = vehicle.getHeading();

        vehicle.updateEffects(dt);
        vehicle.move(dt);

        // exactly the size of the sprite RaceScreen draws: 30x18 car, 26x10 bike, 36x22 truck
        double hl = 15, hw = 9;
        if (vehicle instanceof Bike) { hl = 13; hw = 5; }
        if (vehicle instanceof Truck) { hl = 18; hw = 11; }

        double nx = vehicle.getX();
        double ny = vehicle.getY();
        double h = vehicle.getHeading();

        if (hitsWall(vehicle, nx, ny, h, hl, hw)) {
            // hit the wall: stop dead, and undo the turn too so it can never lock itself in
            vehicle.setPosition(prevX, prevY);
            vehicle.setHeading(prevHeading);
            vehicle.setSpeed(-vehicle.getSpeed() * 0.3);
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

    /** True when any of the four corners of the body is on the grass or outside the wall. */
    private boolean hitsWall(Vehicle v, double x, double y, double heading, double hl, double hw) {
        double rad = Math.toRadians(heading);
        double cos = Math.cos(rad), sin = Math.sin(rad);
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sy = -1; sy <= 1; sy += 2) {
                double px = x + sx * hl * cos - sy * hw * sin;
                double py = y + sx * hl * sin + sy * hw * cos;
                if (track.isOffTrackOrWall(px, py)) {
                    return true;
                }
            }
        }
        return false;
    }

    private void applyTrackObjects(Vehicle vehicle) {
        for (int i = 0; i < track.getTrackObjects().size(); i++) {
            TrackObject object = track.getTrackObjects().get(i);
            if (object.isActive() && object.isTouching(vehicle)) {
                object.applyEffect(vehicle);
            }
        }
    }
    public void unstick(Vehicle v) {
    double hl = 15, hw = 9;
    if (v instanceof Bike)  { hl = 13; hw = 5; }
    if (v instanceof Truck) { hl = 18; hw = 11; }

    double x = v.getX(), y = v.getY(), h = v.getHeading();

    // already clear with a 6px gap from the wall: nothing to fix
    if (!hitsWall(v, x, y, h, hl + 6, hw + 6)) {
        return;
    }

    double[] margins = {6, 0};   // prefer a gap, otherwise just get out of the wall
    for (double m : margins) {
        for (double r = 2; r <= 80; r += 2) {
            for (int a = 0; a < 24; a++) {
                double ang = Math.toRadians(a * 15);
                double nx = x + Math.cos(ang) * r;
                double ny = y + Math.sin(ang) * r;
                if (!hitsWall(v, nx, ny, h, hl + m, hw + m)) {
                    v.setPosition(nx, ny);
                    v.setSpeed(0);
                    return;
                }
            }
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
