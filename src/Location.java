public class Location {

    // Instance variables
    private String locationID;
    private String name;

    // Default constructor
    public Location() {
        locationID = "";
        name = "";
    }

    // Parameterized constructor
    public Location(String locationID, String name) {
        this.locationID = locationID;
        this.name = name;
    }

    // Accessor methods
    public String getLocationID() {
        return locationID;
    }

    public String getName() {
        return name;
    }

    // Mutator methods
    public void setLocationID(String locationID) {
        this.locationID = locationID;
    }

    public void setName(String name) {
        this.name = name;
    }

    // Returns the location information
    @Override
    public String toString() {
        return locationID + " - " + name;
    }
}