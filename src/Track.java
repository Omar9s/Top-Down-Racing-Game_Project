import java.util.ArrayList;
import java.util.List;

import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;

public class Track {
    // ---- the wall is the green in the track picture ----

    private static final String PICTURE = "track.png.jpeg";
    private static final int CELL = 2;        // one mask cell = 2x2 game pixels

    private static boolean[] grassMask;       // built once for the whole program
    private static int maskW, maskH;
    private static boolean maskBuilt;

    // ---- used only when the picture cannot be found ----
    private static final double FALLBACK_MARGIN = 40;
    private static final double FALLBACK_ROAD = 170;

    private double width;
    private double height;
    private final List<Checkpoint> checkpoints = new ArrayList<>();
    private final List<TrackObject> trackObjects = new ArrayList<>();

    public Track(double width, double height) {
        this.width = width;
        this.height = height;
        buildGrassMaskOnce();
        buildCheckpoints();
        buildTrackObjects();
    }

    private static synchronized void buildGrassMaskOnce() {
        if (maskBuilt) {
            return;
        }
        maskBuilt = true;

        Image pic = loadPicture();
        if (pic == null) {
            return;
        }
        PixelReader pr = pic.getPixelReader();
        if (pr == null) {
            return;
        }
        maskW = (int) Math.ceil(1000.0 / CELL);
        maskH = (int) Math.ceil(700.0 / CELL);
        boolean[] m = new boolean[maskW * maskH];

        double sx = pic.getWidth() / 1000.0;
        double sy = pic.getHeight() / 700.0;
        int pw = (int) pic.getWidth();
        int ph = (int) pic.getHeight();

        for (int gy = 0; gy < maskH; gy++) {
            int py = (int) ((gy + 0.5) * CELL * sy);
            if (py < 0) py = 0;
            if (py >= ph) py = ph - 1;
            for (int gx = 0; gx < maskW; gx++) {
                int px = (int) ((gx + 0.5) * CELL * sx);
                if (px < 0) px = 0;
                if (px >= pw) px = pw - 1;
                int argb = pr.getArgb(px, py);
                int r = (argb >> 16) & 255, g = (argb >> 8) & 255, b = argb & 255;
                m[gy * maskW + gx] = g > r + 20 && g > b + 20 && g > 70;
            }
        }
        grassMask = m;
    }

    private static Image loadPicture() {
        java.net.URL url = Track.class.getResource("/images/" + PICTURE);
        if (url != null) {
            Image im = load(url.toExternalForm());
            if (im != null) return im;
        }
        String[] dirs = {"F:/top down racing game/Top-Down-Racing-Game_Project/src/images/",
                         "images/", "src/images/", "../images/"};
        for (String d : dirs) {
            java.io.File f = new java.io.File(d + PICTURE);
            if (!f.exists()) continue;
            Image im = load(f.toURI().toString());
            if (im != null) return im;
        }
        System.out.println("WARNING: " + PICTURE + " not found, using the rectangle");
        return null;
    }

    private static Image load(String url) {
        try {
            Image im = new Image(url);
            return im.isError() ? null : im;
        } catch (Exception e) {
            return null;
        }
    }

    /** True when the point is on the green grass of the picture, or off the track. */
    public boolean isOffTrackOrWall(double x, double y) {
        if (grassMask != null) {
            if (x < 0 || y < 0 || x >= width || y >= height) {
                return true;
            }
            int gx = (int) (x / CELL);
            int gy = (int) (y / CELL);
            if (gx < 0) gx = 0;
            if (gy < 0) gy = 0;
            if (gx >= maskW) gx = maskW - 1;
            if (gy >= maskH) gy = maskH - 1;
            return grassMask[gy * maskW + gx];
        }
        if (x < FALLBACK_MARGIN || x > width - FALLBACK_MARGIN
                || y < FALLBACK_MARGIN || y > height - FALLBACK_MARGIN) {
            return true;
        }
        return x > FALLBACK_MARGIN + FALLBACK_ROAD && x < width - FALLBACK_MARGIN - FALLBACK_ROAD
            && y > FALLBACK_MARGIN + FALLBACK_ROAD && y < height - FALLBACK_MARGIN - FALLBACK_ROAD;
    }

    // ---- checkpoints, objects, start positions ----

    private void buildCheckpoints() {
        double bottomY = height - FALLBACK_MARGIN - FALLBACK_ROAD;
        checkpoints.add(new Checkpoint(0, width * 0.70, bottomY, 20, FALLBACK_ROAD));
        checkpoints.add(new Checkpoint(1, width - FALLBACK_MARGIN - FALLBACK_ROAD, height / 2 - 10, FALLBACK_ROAD, 20));
        checkpoints.add(new Checkpoint(2, width / 2 - 10, FALLBACK_MARGIN, 20, FALLBACK_ROAD));
        checkpoints.add(new Checkpoint(3, FALLBACK_MARGIN, height / 2 - 10, FALLBACK_ROAD, 20));
        checkpoints.add(new Checkpoint(4, width * 0.30, bottomY, 20, FALLBACK_ROAD));
    }

    public List<Checkpoint> getCheckpoints() {
        return checkpoints;
    }

    public List<TrackObject> getTrackObjects() {
        return trackObjects;
    }

    private void buildTrackObjects() {
        double left = FALLBACK_MARGIN + FALLBACK_ROAD / 2;
        double right = width - FALLBACK_MARGIN - FALLBACK_ROAD / 2;
        double top = FALLBACK_MARGIN + FALLBACK_ROAD / 2;
        double bottom = height - FALLBACK_MARGIN - FALLBACK_ROAD / 2;

        trackObjects.add(new Obstacle(right, height * 0.65));
        trackObjects.add(new Obstacle(width * 0.35, top));
        trackObjects.add(new Obstacle(left, height * 0.35));
        trackObjects.add(new Boost(width * 0.62, bottom, 1.5, 2.0));
        trackObjects.add(new Boost(width * 0.60, top, 1.5, 2.0));
        trackObjects.add(new OilSpill(left, height * 0.65, 1.0));
        trackObjects.add(new OilSpill(right, height * 0.40, 1.0));
    }

    /** True only on the frame where the vehicle moves across the finish line (bottom straight, middle). */
    public boolean isFinishLineCrossed(double prevX, double prevY, double x, double y) {
        double lineX = width / 2;
        double lineTop = height - FALLBACK_MARGIN - FALLBACK_ROAD;
        double lineBottom = height - FALLBACK_MARGIN;
        boolean crossed = (prevX < lineX && x >= lineX) || (prevX >= lineX && x < lineX);
        return crossed && y >= lineTop && y <= lineBottom;
    }

    public double getStartX(int slot) {
        return width / 2 - 50 - slot * 50;
    }

    public double getStartY(int slot) {
        double roadTop = height - FALLBACK_MARGIN - FALLBACK_ROAD;
        return roadTop + FALLBACK_ROAD * (slot == 0 ? 0.165 : 0.628);
    }
}
