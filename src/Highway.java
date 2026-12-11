// subclass Highway.java

public class Highway extends Road {

    // Instance variable
    private String highwayNumber;

    // Default constructor
    public Highway() {
        super();
        highwayNumber = "";
    }

    // Parameterized constructor
    public Highway(String roadID, String name, Location start,
                   Location end, double distance, String highwayNumber) {

        super(roadID, name, start, end, distance);
        this.highwayNumber = highwayNumber;
    }

    // Accessor method
    public String getHighwayNumber() {
        return highwayNumber;
    }

    // Mutator method
    public void setHighwayNumber(String highwayNumber) {
        this.highwayNumber = highwayNumber;
    }

    // Returns the type of road
    @Override
    public String getRoadType() {
        return "Highway";
    }

    // Returns highway information
    @Override
    public String toString() {
        return super.toString() + " | Highway Number: "
                + highwayNumber;
    }
}