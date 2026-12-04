public class Checkpoint {
    private int id;
    private double x;
    private double y;
    private double width;
    private double height;

    public Checkpoint(int id, double x, double y, double width, double height) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public int getId() {
        return id;
    }

    //Check if the Vehicle is within the checkpoint area
    public boolean containsPoint(double pointX, double pointY) {
        return pointX >= x && pointX <= x + width && pointY >= y && pointY <= y + height;
    }
        // True if the path from (prevX, prevY) to (px, py) touched the checkpoint area
    public boolean crossedBy(double prevX, double prevY, double px, double py) {
        return Math.max(prevX, px) >= x && Math.min(prevX, px) <= x + width
            && Math.max(prevY, py) >= y && Math.min(prevY, py) <= y + height;
    }
}
