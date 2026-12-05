public class Bike extends Vehicle {

    public Bike() {
        super("Bike", 180, 65, 160);
    }

    @Override
    public void onCollision() {
        //loses 70% of its speed
        setSpeed(getSpeed() * 0.3);
    }

    @Override
    public String getSpecialEffect() {
        return "Hitting an obstacle costs more speed";
    }
}
