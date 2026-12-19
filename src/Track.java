import java.util.ArrayList;
import java.util.List;

public class Track {
    private static final double MARGIN = 51.3;      // gap between window edge and the wall
    private static final double ROAD_WIDTH = 147;   // width of the road on every side
    private static final double OUTER_CORNER_RADIUS = 190;
    private static final double INNER_CORNER_RADIUS = 95;

    private double width;
    private double height;
    private final List<Checkpoint> checkpoints = new ArrayList<>();
    private final List<TrackObject> trackObjects = new ArrayList<>();

    public Track(double width, double height) {
        this.width = width;
        this.height = height;
        buildCheckpoints();
        buildTrackObjects();
    }

    private void buildCheckpoints() {
        double bottomY = height - MARGIN - ROAD_WIDTH;
        // in driving order, ids 0 to 4 
        checkpoints.add(new Checkpoint(0, width * 0.70, bottomY, 20, ROAD_WIDTH));                    // bottom right
        checkpoints.add(new Checkpoint(1, width - MARGIN - ROAD_WIDTH, height / 2 - 10, ROAD_WIDTH, 20)); // right side
        checkpoints.add(new Checkpoint(2, width / 2 - 10, MARGIN, 20, ROAD_WIDTH));                   // top
        checkpoints.add(new Checkpoint(3, MARGIN, height / 2 - 10, ROAD_WIDTH, 20));                  // left side
        checkpoints.add(new Checkpoint(4, width * 0.30, bottomY, 20, ROAD_WIDTH));                    // bottom left
    }

    public List<Checkpoint> getCheckpoints() {
        return checkpoints;
    }

    public List<TrackObject> getTrackObjects() {
        return trackObjects;
    }

    private void buildTrackObjects() {
        double left = MARGIN + ROAD_WIDTH / 2;
        double right = width - MARGIN - ROAD_WIDTH / 2;
        double top = MARGIN + ROAD_WIDTH / 2;
        double bottom = height - MARGIN - ROAD_WIDTH / 2;

        trackObjects.add(new Obstacle(right, height * 0.65));
        trackObjects.add(new Obstacle(width * 0.35, top));
        trackObjects.add(new Obstacle(left, height * 0.35));
        trackObjects.add(new Boost(width * 0.62, bottom, 1.5, 2.0));
        trackObjects.add(new Boost(width * 0.60, top, 1.5, 2.0));
        trackObjects.add(new OilSpill(left, height * 0.65, 0.5));
        trackObjects.add(new OilSpill(right, height * 0.40, 0.5));
    }

    /** True when the point is on the grass in the middle or outside the walls. */
    public boolean isOffTrackOrWall(double x, double y) {
        boolean insideOuter = insideRoundedRect(
                x, y, MARGIN, MARGIN, width - MARGIN, height - MARGIN, OUTER_CORNER_RADIUS);
        double inner = MARGIN + ROAD_WIDTH;
        boolean insideGrass = insideRoundedRect(
                x, y, inner, inner, width - inner, height - inner, INNER_CORNER_RADIUS);
        return !insideOuter || insideGrass; // outside the wall or on the island = not on the road
    }

    private static boolean insideRoundedRect(double x, double y,
            double left, double top, double right, double bottom, double radius) {
        if (x < left || x > right || y < top || y > bottom) {  // outside the plain rectangle, so surely outside
            return false;
        }
        double cx = Math.max(left + radius, Math.min(x, right - radius));
        double cy = Math.max(top + radius, Math.min(y, bottom - radius));
        double dx = x - cx;
        double dy = y - cy;
        return dx * dx + dy * dy <= radius * radius;  // within the radius: inside the rounded shape (corners get cut)
    }

    /** True only on the frame where the vehicle moves across the finish line (bottom straight, middle). */
    public boolean isFinishLineCrossed(double prevX, double prevY, double x, double y) {
        double lineX = width / 2;
        double lineTop = height - MARGIN - ROAD_WIDTH;
        double lineBottom = height - MARGIN;
        boolean crossed = (prevX < lineX && x >= lineX) || (prevX >= lineX && x < lineX);
        return crossed && y >= lineTop && y <= lineBottom;
    }

    public double getStartX(int slot) {
        return width / 2 - 50 - slot * 50;       // behind the finish line, staggered
    }

public double getStartY(int slot) {
        double laneCenter = height - MARGIN - ROAD_WIDTH / 2;   // middle of the bottom road
        return (slot == 0) ? laneCenter - 40 : laneCenter + 40; // one lane above, one below
    }
}