import java.util.ArrayList;
import java.util.HashMap;
import java.util.PriorityQueue;

public class Dijkstra {

    // Stores the results of the shortest route
    public static class RouteResult {

        private ArrayList<Location> path;
        private ArrayList<Road> roads;
        private double distance;

        public RouteResult(ArrayList<Location> path,
                           ArrayList<Road> roads,
                           double distance) {

            this.path = path;
            this.roads = roads;
            this.distance = distance;
        }

        public ArrayList<Location> getPath() {
            return path;
        }

        public ArrayList<Road> getRoads() {
            return roads;
        }

        public double getDistance() {
            return distance;
        }

        public boolean routeFound() {
            return Double.isFinite(distance);
        }
    }

    // Stores a location and its current distance
    private static class Node implements Comparable<Node> {

        private Location location;
        private double distance;

        public Node(Location location, double distance) {
            this.location = location;
            this.distance = distance;
        }

        // Compares nodes based on distance
        @Override
        public int compareTo(Node other) {
            return Double.compare(distance, other.distance);
        }
    }

    // PRE: accepts the graph, starting location and destination
    // POST: returns the shortest route and total distance
    public static RouteResult findShortestPath(Graph graph,
                                               Location start,
                                               Location end) {

        ArrayList<Location> path = new ArrayList<>();
        ArrayList<Road> routeRoads = new ArrayList<>();

        // Checks for invalid locations
        if (start == null || end == null ||
            !graph.getLocations().contains(start) ||
            !graph.getLocations().contains(end)) {

            return new RouteResult(path, routeRoads,
                                   Double.POSITIVE_INFINITY);
        }

        // Stores the shortest known distance to each location
        HashMap<Location, Double> distances = new HashMap<>();

        // Stores the previous location in the route
        HashMap<Location, Location> previous = new HashMap<>();

        // Stores the road used to reach each location
        HashMap<Location, Road> previousRoad = new HashMap<>();

        PriorityQueue<Node> queue = new PriorityQueue<>();

        // Initializes all distances to infinity
        for (Location location : graph.getLocations()) {
            distances.put(location, Double.POSITIVE_INFINITY);
        }

        // Starting location has a distance of zero
        distances.put(start, 0.0);
        queue.add(new Node(start, 0.0));

        // Processes locations in order of shortest distance
        while (!queue.isEmpty()) {

            Node current = queue.poll();

            Location currentLocation = current.location;

            // Skips outdated distances
            if (current.distance > distances.get(currentLocation)) {
                continue;
            }

            // Stops when the destination is reached
            if (currentLocation == end) {
                break;
            }

            // Checks all roads connected to the current location
            for (Road road : graph.getConnectedRoads(currentLocation)) {

                Location neighbor;

                // Determines the opposite end of the road
                if (road.getStart() == currentLocation) {
                    neighbor = road.getEnd();
                } else {
                    neighbor = road.getStart();
                }

                double newDistance = current.distance
                                     + road.getDistance();

                // Updates the distance if a shorter route is found
                if (newDistance < distances.get(neighbor)) {

                    distances.put(neighbor, newDistance);
                    previous.put(neighbor, currentLocation);
                    previousRoad.put(neighbor, road);

                    queue.add(new Node(neighbor, newDistance));
                }
            }
        }

        // Checks whether the destination can be reached
        if (distances.get(end) == Double.POSITIVE_INFINITY) {

            return new RouteResult(path, routeRoads,
                                   Double.POSITIVE_INFINITY);
        }

        // Reconstructs the shortest route
        Location current = end;

        while (current != null) {

            path.add(0, current);

            if (previousRoad.containsKey(current)) {
                routeRoads.add(0, previousRoad.get(current));
            }

            current = previous.get(current);
        }

        return new RouteResult(path, routeRoads,
                               distances.get(end));
    }
}