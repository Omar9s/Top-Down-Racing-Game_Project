/**
 * Represents an oil spill hazard on the track that causes vehicles to lose steering control.
 */
public class OilSpill extends TrackObject {

    private double duration;

    public OilSpill(double x, double y, double duration) {
        super(x, y,56,56);
        this.duration = duration > 0 ? duration : 1.0;
    }

    public OilSpill(double x, double y) {
        this(x, y, 1.0); // shortcut: default slip time (1 second)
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
        v.applySlip(duration);
    }

    @Override
    public String getKind() {
        return "OIL_SPILL";
    }
}
