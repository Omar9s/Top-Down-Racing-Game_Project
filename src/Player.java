
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author pc
 */
public class Player {

    private final String name; // final: never changes after the race starts
    private final Vehicle vehicle; // the vehicle this player drives
    private int lapCount;  // finished laps so far
    private int currentCheckpointIndex; // the next checkpoint this player must pass
    private boolean finished;  // true once all laps are done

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
        return Math.min(lapCount + 1, requiredLaps);  // lap in progress, never above the total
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
            return; // missed a checkpoint: this crossing doesn't count
        }
        lapCount++;  // all checkpoints passed in order: lap done
        currentCheckpointIndex = 0;  // reset so the next lap needs them all again
        if (lapCount >= requiredLaps) {
            finished = true; // last lap done: this player wins the race
        }
    }
}
