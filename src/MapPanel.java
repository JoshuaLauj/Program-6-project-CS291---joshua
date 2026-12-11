import javax.swing.JPanel;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;

public class MapPanel extends JPanel {

    // Instance variables
    private Graph graph;
    private Dijkstra.RouteResult route;

    private HashMap<Location, Point> positions;

    // Constructor
    public MapPanel(Graph graph) {

        this.graph = graph;
        route = null;

        positions = new HashMap<>();

        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(900, 600));
    }

    // Updates the highlighted route
    public void setRoute(Dijkstra.RouteResult route) {

        this.route = route;
        repaint();
    }

    // Removes the highlighted route
    public void clearRoute() {

        route = null;
        repaint();
    }

    // Assigns screen coordinates to each location
    private void calculatePositions() {

        positions.clear();

        ArrayList<Location> locations = graph.getLocations();

        int count = locations.size();

        if (count == 0) {
            return;
        }

        int columns = (int) Math.ceil(Math.sqrt(count));
        int rows = (int) Math.ceil((double) count / columns);

        int horizontalSpacing = getWidth() / (columns + 1);
        int verticalSpacing = getHeight() / (rows + 1);

        for (int i = 0; i < count; i++) {

            int column = i % columns;
            int row = i / columns;

            int x = (column + 1) * horizontalSpacing;
            int y = (row + 1) * verticalSpacing;

            positions.put(locations.get(i), new Point(x, y));
        }
    }

    // Draws the entire map
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        // Makes lines and circles smoother
        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        calculatePositions();

        drawRoads(g2);
        drawLocations(g2);

        g2.dispose();
    }

    // Draws all roads in the graph
    private void drawRoads(Graphics2D g2) {

        for (Road road : graph.getRoads()) {

            Point start = positions.get(road.getStart());
            Point end = positions.get(road.getEnd());

            if (start == null || end == null) {
                continue;
            }

            // Highlights roads used in the shortest route
            if (route != null &&
                route.getRoads().contains(road)) {

                g2.setColor(new Color(34, 139, 34));
                g2.setStroke(new BasicStroke(5));

            } else if (road instanceof Highway) {

                g2.setColor(Color.DARK_GRAY);
                g2.setStroke(new BasicStroke(3));

            } else {

                g2.setColor(Color.GRAY);
                g2.setStroke(new BasicStroke(2));
            }

            // Draws the road between two locations
            g2.drawLine(start.x, start.y, end.x, end.y);
        }

        // Displays road names and distances
        for (Road road : graph.getRoads()) {

            Point start = positions.get(road.getStart());
            Point end = positions.get(road.getEnd());

            if (start == null || end == null) {
                continue;
            }

            int middleX = (start.x + end.x) / 2;
            int middleY = (start.y + end.y) / 2;

            String label = road.getName() + " - "
                    + road.getDistance() + " mi";

            g2.setFont(new Font("Arial", Font.PLAIN, 12));

            FontMetrics fm = g2.getFontMetrics();

            int labelWidth = fm.stringWidth(label);

            // Draws a white background behind the label
            g2.setColor(Color.WHITE);
            g2.fillRect(middleX - labelWidth / 2 - 4,
                        middleY - 15,
                        labelWidth + 8, 20);

            g2.setColor(Color.BLACK);

            g2.drawString(label,
                          middleX - labelWidth / 2,
                          middleY);
        }
    }

    // Draws all locations in the graph
    private void drawLocations(Graphics2D g2) {

        int radius = 20;

        for (Location location : graph.getLocations()) {

            Point point = positions.get(location);

            if (point == null) {
                continue;
            }

            // Highlights locations used in the shortest route
            if (route != null &&
                route.getPath().contains(location)) {

                g2.setColor(new Color(34, 139, 34));

            } else {

                g2.setColor(new Color(30, 100, 210));
            }

            // Draws the location circle
            g2.fillOval(point.x - radius,
                        point.y - radius,
                        radius * 2,
                        radius * 2);

            // Draws the location ID inside the circle
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 14));

            FontMetrics fm = g2.getFontMetrics();

            String id = location.getLocationID();

            g2.drawString(id,
                          point.x - fm.stringWidth(id) / 2,
                          point.y + 5);

            // Draws the location name below the circle
            g2.setColor(Color.BLACK);
            g2.setFont(new Font("Arial", Font.BOLD, 12));

            fm = g2.getFontMetrics();

            String name = location.getName();

            g2.drawString(name,
                          point.x - fm.stringWidth(name) / 2,
                          point.y + radius + 18);
        }
    }
        public Location getLocationAt(Point mousePoint) {

            for (Location location : graph.getLocations()) {

                Point position = positions.get(location);

                if (position != null &&
                    position.distance(mousePoint) <= 20) {

                    return location;
                }
            }

            return null;
        
    }
}