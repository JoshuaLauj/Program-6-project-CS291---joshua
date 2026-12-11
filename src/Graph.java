import java.util.ArrayList;

public class Graph {

    // Instance variables
    private ArrayList<Location> locations;
    private ArrayList<Road> roads;

    // Default constructor
    public Graph() {
        locations = new ArrayList<>();
        roads = new ArrayList<>();
    }

    // Accessor methods
    public ArrayList<Location> getLocations() {
        return new ArrayList<>(locations);
    }

    public ArrayList<Road> getRoads() {
        return new ArrayList<>(roads);
    }

    // Searches for a location using its ID
    public Location findLocation(String locationID) {

        for (Location location : locations) {

            if (location.getLocationID().equalsIgnoreCase(locationID)) {
                return location;
            }
        }

        return null;
    }

    // Searches for a road using its ID
    public Road findRoad(String roadID) {

        for (Road road : roads) {

            if (road.getRoadID().equalsIgnoreCase(roadID)) {
                return road;
            }
        }

        return null;
    }

    // Adds a new location to the graph
    public boolean addLocation(Location location) {

        if (location == null) {
            return false;
        }

        if (location.getLocationID() == null ||
            location.getLocationID().trim().isEmpty() ||
            location.getName() == null ||
            location.getName().trim().isEmpty()) {

            return false;
        }

        if (findLocation(location.getLocationID()) != null) {
            return false;
        }

        locations.add(location);
        return true;
    }

    // Adds a new road to the graph
    public boolean addRoad(Road road) {

        if (road == null) {
            return false;
        }

        if (road.getRoadID() == null ||
            road.getRoadID().trim().isEmpty() ||
            road.getName() == null ||
            road.getName().trim().isEmpty()) {

            return false;
        }

        if (findRoad(road.getRoadID()) != null) {
            return false;
        }

        // Checks that both locations exist in the graph
        if (!locations.contains(road.getStart()) ||
            !locations.contains(road.getEnd())) {

            return false;
        }

        // Prevents a road from connecting to itself
        if (road.getStart() == road.getEnd()) {
            return false;
        }

        // Checks for invalid distances
        if (!Double.isFinite(road.getDistance()) ||
            road.getDistance() <= 0) {

            return false;
        }

        // Validates information specific to each road type
        if (road instanceof LocalRoad) {

            LocalRoad local = (LocalRoad) road;

            if (local.getSpeedLimit() <= 0) {
                return false;
            }

        } else if (road instanceof Highway) {

            Highway highway = (Highway) road;

            if (highway.getHighwayNumber() == null ||
                highway.getHighwayNumber().trim().isEmpty()) {

                return false;
            }
        }

        roads.add(road);
        return true;
    }

    // Deletes a location and its connected roads
    public boolean deleteLocation(String locationID) {

        Location location = findLocation(locationID);

        if (location == null) {
            return false;
        }

        // Removes all roads connected to this location
        for (int i = roads.size() - 1; i >= 0; i--) {

            Road road = roads.get(i);

            if (road.getStart() == location ||
                road.getEnd() == location) {

                roads.remove(i);
            }
        }

        locations.remove(location);
        return true;
    }

    // Deletes a road from the graph
    public boolean deleteRoad(String roadID) {

        Road road = findRoad(roadID);

        if (road == null) {
            return false;
        }

        roads.remove(road);
        return true;
    }

    // Modifies the name of an existing location
    public boolean modifyLocation(String locationID, String newName) {

        Location location = findLocation(locationID);

        if (location == null ||
            newName == null ||
            newName.trim().isEmpty()) {

            return false;
        }

        location.setName(newName);
        return true;
    }

    // Modifies the name and distance of an existing road
    public boolean modifyRoad(String roadID, String newName,
                              double newDistance) {

        Road road = findRoad(roadID);

        if (road == null ||
            newName == null ||
            newName.trim().isEmpty() ||
            !Double.isFinite(newDistance) ||
            newDistance <= 0) {

            return false;
        }

        road.setName(newName);
        road.setDistance(newDistance);

        return true;
    }

    // Displays all locations
    public void displayLocations() {

        System.out.println("\nAvailable Locations:");

        if (locations.isEmpty()) {
            System.out.println("No locations available.");
        }

        for (Location location : locations) {
            System.out.println(location);
        }
    }

    // Displays all roads
    public void displayRoads() {

        System.out.println("\nAvailable Roads:");

        if (roads.isEmpty()) {
            System.out.println("No roads available.");
        }

        for (Road road : roads) {
            System.out.println(road);
        }
    }

    // Returns all roads connected to a location
    public ArrayList<Road> getConnectedRoads(Location location) {

        ArrayList<Road> connectedRoads = new ArrayList<>();

        for (Road road : roads) {

            if (road.getStart() == location ||
                road.getEnd() == location) {

                connectedRoads.add(road);
            }
        }

        return connectedRoads;
    }
}