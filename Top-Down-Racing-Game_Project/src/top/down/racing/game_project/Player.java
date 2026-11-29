package top.down.racing.game_project;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author pc
 */
public class Player {

    private final String name;
    private final Vehicle vehicle;
    private int lapCount;
    private int currentCheckpointIndex;
    private boolean finished;

    public Player(String name, Vehicle vehicle) {
        this.name = name;
        this.vehicle = vehicle;
        this.lapCount = 0;
        this.currentCheckpointIndex = 0;
        this.finished = false;
    }

    public String getName() {
        return name;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public int getLapCount() {
        return lapCount;
    }

    public int getCurrentCheckpointIndex() {
        return currentCheckpointIndex;
    }

    public boolean isFinished() {
        return finished;
    }

    // The lap shown on the HUD, for example "Lap 2/3"
    public int getCurrentLap(int requiredLaps) {
        return Math.min(lapCount + 1, requiredLaps);
    }

    // Counts the checkpoint only if it is the next one in order (ids start at 0)
    public void updateCheckpointProgress(Checkpoint cp, int total) {
        if (finished) {
            return;
        }
        if (currentCheckpointIndex < total && cp.getId() == currentCheckpointIndex) {
            currentCheckpointIndex++;
        }
    }

    // Called when the player crosses the finish line
    public void tryCompleteLap(int total, int requiredLaps) {
        if (finished || currentCheckpointIndex < total) {
            return;
        }
        lapCount++;
        currentCheckpointIndex = 0;
        if (lapCount >= requiredLaps) {
            finished = true;
        }
    }
}
