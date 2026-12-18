
/**
 *
 * @author ziadhindawy
 */

import javafx.geometry.Rectangle2D;

public class TrackObject {
    private static final double VEHICLE_SIZE = 32;   // Vehicles hitbox size

    private double x;
    private double y;
    private double width;
    private double height;
    private boolean active;

    public TrackObject(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.active = true; // true -> its placed in the track. false -> disappears from the track (obstacle,boost,oilSpill)
    }

    public TrackObject(double x, double y) {
        this(x, y, 20, 20); // default width and height
    }

    public boolean isTouching(Vehicle v) {
        Rectangle2D vehicleBox = new Rectangle2D(
            v.getX() - VEHICLE_SIZE / 2,    // hitbox starting point from the left
            v.getY() - VEHICLE_SIZE / 2,    // hitbox starting point from the top
            VEHICLE_SIZE,                   // hitbox width
            VEHICLE_SIZE );                 // hitbox length
        return getBounds().intersects(vehicleBox); //checking whether the object is thouching the vehicle or not
    }
    
    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public boolean isActive() {
        return active;
    }
    
    protected void deactivate() {
        active = false; // when the vehicle collides with the object it disappears  
    }
    
    public void applyEffect(Vehicle v){
    
    }
    public String getKind(){// to know the kind of obstacle to draw it in RaceScreen
        return "NONE";
    }
    
    public Rectangle2D getBounds() {
    return new Rectangle2D(x, y, width, height); //Track object hitbox
}
    
    
}
