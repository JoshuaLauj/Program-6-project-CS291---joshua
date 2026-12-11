public abstract class Road {

    // Instance variables
    private String roadID;
    private String name;
    private Location start;
    private Location end;
    private double distance;

    // Default constructor
    public Road() {
        roadID = "";
        name = "";
        start = null;
        end = null;
        distance = 0.0;
    }

    // Parameterized constructor
    public Road(String roadID, String name, Location start,
                Location end, double distance) {

        this.roadID = roadID;
        this.name = name;
        this.start = start;
        this.end = end;
        this.distance = distance;
    }

    // Accessor methods
    public String getRoadID() {
        return roadID;
    }

    public String getName() {
        return name;
    }

    public Location getStart() {
        return start;
    }

    public Location getEnd() {
        return end;
    }

    public double getDistance() {
        return distance;
    }

    // Mutator methods
    public void setRoadID(String roadID) {
        this.roadID = roadID;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setStart(Location start) {
        this.start = start;
    }

    public void setEnd(Location end) {
        this.end = end;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    // Abstract method implemented by subclasses
    public abstract String getRoadType();

    // Returns road information
    @Override
    public String toString() {
        return roadID + " - " + name
                + " | " + start.getName()
                + " to " + end.getName()
                + " | " + distance + " miles";
    }
}