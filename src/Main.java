import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Scanner;
import javax.swing.SwingUtilities;

public class Main {

    static String locationFile = "locations.csv";
    static String roadFile = "roads.csv";
    static String errorFile = "error.txt";

    public static void main(String[] args) {

        System.out.println("Welcome to Community Route Finder");

        Graph graph = new Graph();

        try (PrintWriter error = new PrintWriter(errorFile)) {

            readLocations(graph, error);
            readRoads(graph, error);

        } catch (FileNotFoundException e) {

            System.out.println("Unable to create error file.");
            return;
        }

        // Opens the Java Swing application
        SwingUtilities.invokeLater(() -> {

            GPSFrame frame = new GPSFrame(graph);

            frame.setVisible(true);
        });
    }

    // PRE: accepts the graph and error writer
    // POST: reads and adds locations to the graph
    public static void readLocations(Graph graph, PrintWriter error) {

        try (Scanner input = new Scanner(new File(locationFile))) {

            int lineNumber = 0;

            while (input.hasNextLine()) {

                String line = input.nextLine();
                lineNumber++;

                String[] tokens = line.split(",", -1);

                // Checks the number of fields
                if (tokens.length != 2) {

                    error.println("Location line " + lineNumber
                            + ": Invalid number of fields: " + line);

                    continue;
                }

                String locationID = tokens[0].trim();
                String name = tokens[1].trim();

                Location location = new Location(locationID, name);

                // Adds the location after validation
                if (!graph.addLocation(location)) {

                    error.println("Location line " + lineNumber
                            + ": Invalid or duplicate location: " + line);
                }
            }

        } catch (FileNotFoundException e) {

            error.println("Location file not found.");
            System.out.println("Location file not found.");
        }
    }

    // PRE: accepts the graph and error writer
    // POST: reads and adds roads to the graph
    public static void readRoads(Graph graph, PrintWriter error) {

        try (Scanner input = new Scanner(new File(roadFile))) {

            int lineNumber = 0;

            while (input.hasNextLine()) {

                String line = input.nextLine();
                lineNumber++;

                String[] tokens = line.split(",", -1);

                // Checks the number of fields
                if (tokens.length != 7) {

                    error.println("Road line " + lineNumber
                            + ": Invalid number of fields: " + line);

                    continue;
                }

                try {

                    String roadID = tokens[0].trim();
                    String type = tokens[1].trim();
                    String startID = tokens[2].trim();
                    String endID = tokens[3].trim();
                    String name = tokens[4].trim();

                    double distance =
                            Double.parseDouble(tokens[5].trim());

                    Location start = graph.findLocation(startID);
                    Location end = graph.findLocation(endID);

                    // Checks that both locations exist
                    if (start == null || end == null) {

                        error.println("Road line " + lineNumber
                                + ": Location does not exist: " + line);

                        continue;
                    }

                    Road road;

                    // Creates a Highway object
                    if (type.equalsIgnoreCase("H")) {

                        String highwayNumber = tokens[6].trim();

                        road = new Highway(roadID, name, start,
                                end, distance, highwayNumber);
                    }

                    // Creates a LocalRoad object
                    else if (type.equalsIgnoreCase("L")) {

                        int speedLimit =
                                Integer.parseInt(tokens[6].trim());

                        road = new LocalRoad(roadID, name, start,
                                end, distance, speedLimit);
                    }

                    // Checks for an invalid road type
                    else {

                        error.println("Road line " + lineNumber
                                + ": Invalid road type: " + line);

                        continue;
                    }

                    // Adds the road after validation
                    if (!graph.addRoad(road)) {

                        error.println("Road line " + lineNumber
                                + ": Invalid or duplicate road: " + line);
                    }

                } catch (NumberFormatException e) {

                    error.println("Road line " + lineNumber
                            + ": Invalid numeric data: " + line);
                }
            }

        } catch (FileNotFoundException e) {

            error.println("Road file not found.");
            System.out.println("Road file not found.");
        }
    }
}