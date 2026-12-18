/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author ziadhindawy
 */
public class Obstacle extends TrackObject{

    public Obstacle(double x, double y) {
        super(x, y,30,30);
    }
    
    public void applyEffect(Vehicle v){
        v.onCollision(); // Slows down or stops the vehicle depending whether it is a sports car or a truck
        deactivate();    // makes (active = false) and the obstacle is removed from the track 
    }
    
    @Override
    public String getKind(){
        return "OBSTACLE";
    }
}
