public class Truck extends Vehicle {

    public Truck() {
        super("Truck", 140, 35, 60);
    }

    @Override
    public void onCollision() {
        //loses 10% of its speed
        setSpeed(getSpeed() * 0.9);
    }

    @Override
    public String getSpecialEffect() {
        return "Obstacles slow it down much less";
    }
}
