public class LocalRoad extends Road {

    private int speedLimit;

    // Default constructor
    public LocalRoad() {
        super();
        speedLimit = 0;
    }

    // Parameterized constructor
    public LocalRoad(String roadID, String name, Location start,
                     Location end, double distance, int speedLimit) {

        super(roadID, name, start, end, distance);
        this.speedLimit = speedLimit;
    }

    // Accessor method
    public int getSpeedLimit() {
        return speedLimit;
    }

    // Mutator method
    public void setSpeedLimit(int speedLimit) {
        this.speedLimit = speedLimit;
    }

    @Override
    public String getRoadType() {
        return "Local Road";
    }

    @Override
    public String toString() {
        return super.toString() + " | Speed Limit: "
                + speedLimit + " mph";
    }
}