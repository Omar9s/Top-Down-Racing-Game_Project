public class SportsCar extends Vehicle {

    public SportsCar() {
        super("Sports Car", 220, 80, 120);
    }

    @Override
    public void onCollision() {
        //loses 50% of its speed
        setSpeed(getSpeed() * 0.5);
        //lose control 0.5 second
        applySlip(0.5);
    }

    @Override
    public String getSpecialEffect() {
        return "Loses more control after hitting an obstacle";
    }
}
