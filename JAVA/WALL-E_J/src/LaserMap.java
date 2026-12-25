import javax.swing.*;
import java.awt.*;
// Window that visualizes a laser scan as a 2D polar map (points + distance rings + angle labels)
public class LaserMap extends JFrame {

    // Holds the scan data (angle + distance points) to be rendered in the map
    private final LaserScanData scan;

    // Creates the map window and initializes the content panel for rendering
    public LaserMap(LaserScanData scan) {
        this.scan = scan;
        setTitle("Map");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 800);

        // Set custom drawing panel as the window content
        setContentPane(new MapPanel());

        // Center the window on screen and show it
        setLocationRelativeTo(null);
        setVisible(true);
    }


    // Panel responsible for drawing the map visualization
    private class MapPanel extends JPanel {

        // Paints the scan visualization: center point, rings, scan points, and angle labels
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            // Current panel dimensions and center point (origin of the scan)
            int width = getWidth();
            int height = getHeight();
            int cx = width / 2;
            int cy = height / 2;

            // Draw the robot/sensor position as a small dot in the center
            g.fillOval(cx -4, cy -4, 8, 8);

            // Maximum distance (mm) represented by the outer ring and scaling radius in pixels
            double maxDist = 2000;
            double maxRadiusPx = Math.min(width, height)/ 2.0 -30;

            // Use Graphics2D for better rendering options (antialiasing, fonts, etc.)
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Font used for distance ring labels
            g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));


            // Distance rings in mm (visual grid for easier distance estimation)
            int[] rings = {500, 1000, 1500, 2000};

            // Draw the distance rings and their labels
            for (int dist : rings) {
                // Convert distance to pixel radius using maxDist/maxRadiusPx scaling
                double rr = (dist / maxDist) * maxRadiusPx;
                int rPix = (int) Math.round(rr);

                // Draw circle for this distance ring
                g2.drawOval(cx - rPix, cy - rPix, 2 * rPix, 2 * rPix);

                // Draw label below the ring (centered); converting mm to cm for display
                String label = (dist / 10) + " cm";   // oder dist + " mm"
                FontMetrics fm = g2.getFontMetrics();
                int lx = cx - fm.stringWidth(label) / 2;
                int ly = cy + rPix + fm.getAscent() + 2;
                g2.drawString(label, lx, ly);

            }

            // Draw each scan point as a dot at its polar position
            for(ScanPoint p : scan.getScanPoints()){

                // Read distance and clamp to maxDist to avoid drawing outside the map
                double d= p.distance();
                if(d > maxDist){
                    d = maxDist;
                }

                // Convert scan angle to radians and rotate so that "forward" is at the top
                double WinkelRad = Math.toRadians(90 - p.degree());

                // Convert distance to pixel radius
                double r = (d/ maxDist)*maxRadiusPx;

                // Polar-to-Cartesian conversion (screen coordinates: y grows downward)
                int x = (int) Math.round( cx + r*Math.sin(WinkelRad));
                int y = (int) Math.round( cy - r*Math.cos(WinkelRad));

                // Draw point marker
                g.fillOval(x -2, y -2, 4, 4);
            }

            // Ensure antialiasing is enabled for text and shapes
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Font used for angle labels around the map
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));

            // Angle ticks (degrees) displayed on both sides around the outer edge
            int[] ticks = {0, 23, 45, 68, 90};

            // Radius for placing labels slightly outside the outer ring
            double labelRadius = maxRadiusPx + 22;

            // Draw +angle labels on the right and -angle labels on the left
            for (int a : ticks) {
                // Right side (+)
                drawAngleLabel(g2, cx, cy, labelRadius, +a, (a == 0) ? "0°" : "+" + a + "°");
                // Left side (-), skipping duplicate 0°
                if (a != 0) {
                    drawAngleLabel(g2, cx, cy, labelRadius, -a, "-" + a + "°");
                }
            }
        }

    }

    // Draws a single angle label (text) on a circle around the center for the given angle
    private void drawAngleLabel(Graphics2D g2, int cx, int cy, double radius, int deg, String text) {
        double ang = Math.toRadians(deg);

        // Compute label position using a polar-to-Cartesian transform
        int x = (int) Math.round(cx + radius * Math.sin(ang));
        int y = (int) Math.round(cy - radius * Math.cos(ang));

        // Measure text size to center it around the computed position
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(text);
        int h = fm.getAscent();

        // Draw the label centered at (x, y)
        g2.drawString(text, x - w / 2, y + h / 2);
    }
}
