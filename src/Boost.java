/**
 * Represents a speed boost pad on the track.
 */
public class Boost extends TrackObject {

    private double multiplier;
    private double duration;

    public Boost(double x, double y, double multiplier, double duration) {
        super(x, y,60,27);
        this.multiplier = multiplier > 0 ? multiplier : 1.5;
        this.duration = duration > 0 ? duration : 2.0;
    }

    public Boost(double x, double y) {
        this(x, y, 1.5, 2.0);  // shortcut: default boost (1.5x for 2 seconds)
    }

    public double getMultiplier() {
        return multiplier;
    }

    public void setMultiplier(double multiplier) {
        if (multiplier > 0) {
            this.multiplier = multiplier;
        }
    }

    public double getDuration() {
        return duration;
    }

    public void setDuration(double duration) {
        if (duration > 0) {
            this.duration = duration;
        }
    }

    @Override
    public void applyEffect(Vehicle v) {
        if (!isActive() || v == null) {
            return;
        }
        v.applyBoost(multiplier, duration);
    }

    @Override
    public String getKind() {
        return "BOOST";
    }
}
