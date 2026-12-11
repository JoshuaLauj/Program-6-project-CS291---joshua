import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GPSFrame extends JFrame {

    // Instance variables
    private Graph graph;
    private MapPanel mapPanel;

    private JComboBox<Location> startBox;
    private JComboBox<Location> endBox;

    private JTextArea outputArea;

    // Constructor
    public GPSFrame(Graph graph) {

        this.graph = graph;

        setTitle("Community Route Finder");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));

        mapPanel = new MapPanel(graph);

        startBox = new JComboBox<>();
        endBox = new JComboBox<>();

        outputArea = new JTextArea(8, 40);
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 14));

        // Adds the different sections to the window
        add(createTopPanel(), BorderLayout.NORTH);
        add(mapPanel, BorderLayout.CENTER);
        add(createControlPanel(), BorderLayout.EAST);
        add(new JScrollPane(outputArea), BorderLayout.SOUTH);

        refreshLocations();

        // Clears old routes when selections change
        startBox.addActionListener(e -> clearRoute());
        endBox.addActionListener(e -> clearRoute());

        // Allows users to select vertices on the map
        mapPanel.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                Location location =
                        mapPanel.getLocationAt(e.getPoint());

                if (location != null) {

                    if (SwingUtilities.isLeftMouseButton(e)) {
                        startBox.setSelectedItem(location);
                    }

                    else if (SwingUtilities.isRightMouseButton(e)) {
                        endBox.setSelectedItem(location);
                    }
                }
            }
        });

        outputArea.setText("Welcome to Community Route Finder!\n"
                + "Select a starting location and destination.");
    }

    // Creates the top navigation panel
    private JPanel createTopPanel() {

        JPanel panel = new JPanel(new FlowLayout());

        JButton findButton = new JButton("Find Shortest Route");
        JButton clearButton = new JButton("Clear Route");

        panel.add(new JLabel("Starting Location:"));
        panel.add(startBox);

        panel.add(new JLabel("Destination:"));
        panel.add(endBox);

        panel.add(findButton);
        panel.add(clearButton);

        findButton.addActionListener(e -> findRoute());
        clearButton.addActionListener(e -> clearRoute());

        return panel;
    }

    // Creates the data management panel
    private JPanel createControlPanel() {

        JPanel panel = new JPanel(new GridLayout(8, 1, 5, 5));

        panel.setBorder(
                BorderFactory.createTitledBorder("Manage Map"));

        addButton(panel, "Add Location", () -> addLocation());
        addButton(panel, "Delete Location", () -> deleteLocation());
        addButton(panel, "Modify Location", () -> modifyLocation());
        addButton(panel, "Display Locations", () -> displayLocations());

        addButton(panel, "Add Road", () -> addRoad());
        addButton(panel, "Delete Road", () -> deleteRoad());
        addButton(panel, "Modify Road", () -> modifyRoad());
        addButton(panel, "Display Roads", () -> displayRoads());

        return panel;
    }

    // Creates a button and assigns its action
    private void addButton(JPanel panel, String name,
                           Runnable action) {

        JButton button = new JButton(name);

        button.addActionListener(e -> action.run());

        panel.add(button);
    }

    // Updates the starting and destination menus
    private void refreshLocations() {

        Location oldStart =
                (Location) startBox.getSelectedItem();

        Location oldEnd =
                (Location) endBox.getSelectedItem();

        startBox.removeAllItems();
        endBox.removeAllItems();

        for (Location location : graph.getLocations()) {

            startBox.addItem(location);
            endBox.addItem(location);
        }

        if (graph.getLocations().contains(oldStart)) {
            startBox.setSelectedItem(oldStart);
        }

        if (graph.getLocations().contains(oldEnd)) {
            endBox.setSelectedItem(oldEnd);
        }

        else if (endBox.getItemCount() > 1) {
            endBox.setSelectedIndex(endBox.getItemCount() - 1);
        }
    }

    // Refreshes the map after data changes
    private void refreshMap() {

        refreshLocations();
        clearRoute();
        mapPanel.repaint();
    }

    // Calculates the shortest route
    private void findRoute() {

        Location start =
                (Location) startBox.getSelectedItem();

        Location end =
                (Location) endBox.getSelectedItem();

        if (start == null || end == null) {

            showError("Please select two valid locations.");
            return;
        }

        Dijkstra.RouteResult result =
                Dijkstra.findShortestPath(graph, start, end);

        if (!result.routeFound()) {

            mapPanel.clearRoute();
            outputArea.setText("No route available.");
            showError("No route exists between these locations.");
            return;
        }

        mapPanel.setRoute(result);

        outputArea.setText("Shortest Route:\n\n");

        for (int i = 0; i < result.getPath().size(); i++) {

            outputArea.append(
                    result.getPath().get(i).getName());

            if (i < result.getPath().size() - 1) {
                outputArea.append(" -> ");
            }
        }

        outputArea.append("\n\nRoads Used:\n");

        for (Road road : result.getRoads()) {

            outputArea.append(road.getName() + " - "
                    + road.getDistance() + " miles\n");
        }

        outputArea.append(String.format(
                "\nTotal Distance: %.2f miles",
                result.getDistance()));
    }

    // Clears the current route
    private void clearRoute() {

        mapPanel.clearRoute();
        outputArea.setText("");
    }

    // Collects input from the user
    private String getInput(String message) {

        String input =
                JOptionPane.showInputDialog(this, message);

        if (input == null) {
            return null;
        }

        return input.trim();
    }

    // Displays an error message
    private void showError(String message) {

        JOptionPane.showMessageDialog(this, message,
                "Invalid Input", JOptionPane.ERROR_MESSAGE);
    }

    // Displays a success message
    private void showSuccess(String message) {

        outputArea.setText(message);

        JOptionPane.showMessageDialog(this, message,
                "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    // Adds a new location
    private void addLocation() {

        String id = getInput("Enter new location ID:");

        if (id == null) return;

        String name = getInput("Enter location name:");

        if (name == null) return;

        Location location = new Location(id, name);

        if (graph.addLocation(location)) {

            refreshMap();
            showSuccess("Location successfully added.");

        } else {

            showError("Invalid or duplicate location.");
        }
    }

    // Deletes an existing location
    private void deleteLocation() {

        String id = getInput("Enter location ID to delete:");

        if (id == null) return;

        if (graph.findLocation(id) == null) {

            showError("Location does not exist.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Delete this location and all connected roads?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {

            if (graph.deleteLocation(id)) {

                refreshMap();
                showSuccess("Location successfully deleted.");
            }
        }
    }

    // Modifies an existing location
    private void modifyLocation() {

        String id = getInput("Enter location ID to modify:");

        if (id == null) return;

        String name = getInput("Enter the new location name:");

        if (name == null) return;

        if (graph.modifyLocation(id, name)) {

            refreshMap();
            showSuccess("Location successfully modified.");

        } else {

            showError("Location does not exist or name is invalid.");
        }
    }

    // Displays all locations
    private void displayLocations() {

        outputArea.setText("Available Locations:\n\n");

        if (graph.getLocations().isEmpty()) {
            outputArea.append("No locations available.");
        }

        for (Location location : graph.getLocations()) {

            outputArea.append(location.toString() + "\n");
        }
    }

    // Adds a new road
    private void addRoad() {

        String id = getInput("Enter new road ID:");

        if (id == null) return;

        String type = getInput("Enter road type: H or L");

        if (type == null) return;

        if (!type.equalsIgnoreCase("H") &&
            !type.equalsIgnoreCase("L")) {

            showError("Road type must be H or L.");
            return;
        }

        String startID = getInput("Enter starting location ID:");

        if (startID == null) return;

        String endID = getInput("Enter ending location ID:");

        if (endID == null) return;

        Location start = graph.findLocation(startID);
        Location end = graph.findLocation(endID);

        if (start == null || end == null) {

            showError("One or both locations do not exist.");
            return;
        }

        String name = getInput("Enter road name:");

        if (name == null) return;

        String distanceInput = getInput("Enter distance in miles:");

        if (distanceInput == null) return;

        try {

            double distance = Double.parseDouble(distanceInput);

            if (!Double.isFinite(distance) || distance <= 0) {

                showError("Distance must be greater than zero.");
                return;
            }

            Road road;

            if (type.equalsIgnoreCase("H")) {

                String highwayNumber =
                        getInput("Enter highway number:");

                if (highwayNumber == null) return;

                road = new Highway(id, name, start, end,
                        distance, highwayNumber);

            } else {

                String speedInput =
                        getInput("Enter speed limit:");

                if (speedInput == null) return;

                int speedLimit = Integer.parseInt(speedInput);

                if (speedLimit <= 0) {

                    showError("Speed limit must be greater than zero.");
                    return;
                }

                road = new LocalRoad(id, name, start, end,
                        distance, speedLimit);
            }

            if (graph.addRoad(road)) {

                refreshMap();
                showSuccess("Road successfully added.");

            } else {

                showError("Invalid or duplicate road.");
            }

        } catch (NumberFormatException e) {

            showError("Please enter valid numeric data.");
        }
    }

    // Deletes an existing road
    private void deleteRoad() {

        String id = getInput("Enter road ID to delete:");

        if (id == null) return;

        if (graph.deleteRoad(id)) {

            refreshMap();
            showSuccess("Road successfully deleted.");

        } else {

            showError("Road does not exist.");
        }
    }

    // Modifies an existing road
    private void modifyRoad() {

        String id = getInput("Enter road ID to modify:");

        if (id == null) return;

        Road road = graph.findRoad(id);

        if (road == null) {

            showError("Road does not exist.");
            return;
        }

        String name = getInput("Enter new road name:");

        if (name == null) return;

        String distanceInput = getInput("Enter new distance:");

        if (distanceInput == null) return;

        try {

            double distance = Double.parseDouble(distanceInput);

            if (graph.modifyRoad(id, name, distance)) {

                refreshMap();
                showSuccess("Road successfully modified.");

            } else {

                showError("Invalid road name or distance.");
            }

        } catch (NumberFormatException e) {

            showError("Distance must be a valid number.");
        }
    }

    // Displays all roads
    private void displayRoads() {

        outputArea.setText("Available Roads:\n\n");

        if (graph.getRoads().isEmpty()) {
            outputArea.append("No roads available.");
        }

        for (Road road : graph.getRoads()) {

            outputArea.append(road.toString() + "\n");
        }
    }
}