public abstract class Vehicle {

    private  String name;
    private  double maxSpeed;
    private  double acceleration;
    private  double handling;

    private double speed;
    private double heading; // degrees, 0..360
    private double x;
    private double y;

    private double boostTimer;
    private double slipTimer;
    private double boostMultiplier = 1.0; // extra field: the diagram only stores the timer

    protected Vehicle(String name, double maxSpeed, double acceleration, double handling) {
        this.name = name;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.handling = handling;
    }

    // ---------- Getters / setters ----------

    public String getName() {
        return name;
    }

    public double getMaxSpeed() {
        return maxSpeed;
    }

    public double getAcceleration() {
        return acceleration;
    }

    public double getHandling() {
        return handling;
    }

    public double getSpeed() {
        return speed;
    }

    public double getHeading() {
        return heading;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getBoostTimer() {
        return boostTimer;
    }

    public double getSlipTimer() {
        return slipTimer;
    }

    public double getBoostMultiplier() {
        return boostMultiplier;
    }

    public void setName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            this.name = name;
        }
    }

    public void setMaxSpeed(double maxSpeed) {
        if (isPositive(maxSpeed)) {
            this.maxSpeed = maxSpeed;
        }
    }

    public void setAcceleration(double acceleration) {
        if (isPositive(acceleration)) {
            this.acceleration = acceleration;
        }
    }

    public void setHandling(double handling) {
        if (isPositive(handling)) {
            this.handling = handling;
        }
    }

    public void setSpeed(double speed) {
        if (!isValidNumber(speed)) {
            return;
        }
        // a vehicle can never be faster than its top speed, raised while a boost is running
        this.speed = Math.max(-maxSpeed, Math.min(speed, maxSpeed * boostMultiplier));
    }

    public void setHeading(double heading) {
        if (!isValidNumber(heading)) {
            return;
        }
        heading = heading % 360;
        if (heading < 0) {
            heading = heading + 360;
        }
        this.heading = heading;
    }

    public void setX(double x) {
        if (isValidNumber(x)) {
            this.x = x;
        }
    }

    public void setY(double y) {
        if (isValidNumber(y)) {
            this.y = y;
        }
    }

    public void setBoostTimer(double boostTimer) {
        if (isValidNumber(boostTimer)) {
            this.boostTimer = Math.max(0, boostTimer);
        }
    }

    public void setSlipTimer(double slipTimer) {
        if (isValidNumber(slipTimer)) {
            this.slipTimer = Math.max(0, slipTimer);
        }
    }

    public void setBoostMultiplier(double boostMultiplier) {
        // a boost can only raise the limit, never lower it below the normal top speed
        if (isValidNumber(boostMultiplier) && boostMultiplier >= 1.0) {
            this.boostMultiplier = boostMultiplier;
        }
    }

    public void setPosition(double x, double y) {
        if (isValidNumber(x) && isValidNumber(y)) {
            this.x = x;
            this.y = y;
        }
    }

    // ---------- Checks used by the setters ----------
    private static boolean isValidNumber(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value);
    }

    private static boolean isPositive(double value) {
        return isValidNumber(value) && value > 0;
    }

    // ---------- Driving ----------
    public void accelerate(double dt) {
    double limit = maxSpeed;
    if (boostTimer > 0) {
        limit = maxSpeed * boostMultiplier;
    }
    speed = speed + acceleration * dt;
    if (speed > limit) {
        speed = limit;
    }
}

// brake and reversve in one function
    public void brake(double dt) {
    if(speed > 0)                               // brake condition
        speed = speed - acceleration * 2 * dt;

    else if (speed > -40)          // reverse condition
        speed = speed - acceleration * 0.5 * dt;
    else if (speed < -40)   
        speed = -40;                            // reverse speed limit
        
}

    public void steerLeft(double dt) {
        steer(-dt); 
    }
    
    public void steerRight(double dt) {
        steer(dt); 
    }

 private void steer(double signedDt) {
    //if sliperTimer bigger than zero make grip = 0.1 to lose control
    double grip = 1.0;
    if (slipTimer > 0) {
        grip = 0.1;
    }

    // getting the magnitude of the speed whether it is  positive or negative
    double absSpeed = speed;
    if (absSpeed < 0) {
        absSpeed = -absSpeed;
    }

    // if speadFactor = 1 then complete turn if = 1/2 then half turn depend on absSpeed
    // so that if the Vehicle is at a full stop it doesnt turn and the speed of the turn depends on the speed of the car
    double speedFactor = absSpeed / 50.0;
    if (speedFactor > 1.0) {
        speedFactor = 1.0;
    }

    // if direction = 1 moves forward and when turns turns left  if direction = -1 moves backward and when turns left turns right 
    // makes the the turning of the vehicle when in reverse realistic
    double direction = 1.0;
    if (speed < 0) {
        direction = -1.0;
    }

    heading = heading + handling * grip * speedFactor * direction * signedDt;

    if (heading < 0) {
        heading = heading + 360;
    }
    if (heading >= 360) {
        heading = heading - 360;
    }
}


    public void move(double dt) {
        double rad = Math.toRadians(heading);
        x += Math.cos(rad) * speed * dt;
        y += Math.sin(rad) * speed * dt;
    }

    // ---------- Effects ----------
    public void applyBoost(double multiplier, double duration) {
        this.boostMultiplier = multiplier;
        this.boostTimer = duration;
    }

    public void applySlip(double duration) {
        this.slipTimer = duration;
    }

   public void updateEffects(double dt) {
       
    if (boostTimer > 0) {
        boostTimer = boostTimer - dt;
        
        if (boostTimer <= 0) {
            boostTimer = 0;
            boostMultiplier = 1.0;
        }
    }
    if (slipTimer > 0) {
        slipTimer = slipTimer - dt;
        if (slipTimer <= 0) {
            slipTimer = 0;
        }
    }
    if (speed > maxSpeed && boostTimer == 0) {
        speed = speed - acceleration * dt;   
        if (speed < maxSpeed) {
            speed = maxSpeed;               
        }
    }
}

    // ---------- Abstract behaviour ----------
    public abstract void onCollision();

    public abstract String getSpecialEffect();

    @Override
    public String toString() {
        return String.format("%s [speed=%.1f, heading=%.1f, pos=(%.1f, %.1f)]",
                name, speed, heading, x, y);
    }
}
