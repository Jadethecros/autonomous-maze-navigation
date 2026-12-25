import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;

// Interactive map panel that visualizes the robot path from odometry ticks,
// supporting zoom/pan and re-computation with adjustable odometry parameters
public class MapPanel extends JPanel {

    //Class for saving the unchanged sent value from the Bot
    public static class TickSample {
        public final int ticksL;
        public final int ticksR;
        public TickSample(int ticksL, int ticksR) {
            this.ticksL = ticksL;
            this.ticksR = ticksR;
        }
    }

    //Class for position and rotation of the Bot on the Map
    private static class Pose {
        public final double x;   // cm
        public final double y;   // cm
        public final double th;  // rad
        public Pose(double x, double y, double th) {
            this.x = x; this.y = y; this.th = th;
        }
    }
    //List to safe the received ticks and Displayed Path on the Map
    private final List<TickSample> rawTicks = new ArrayList<>();
    private final List<Pose> dispPath = new ArrayList<>();

    // View: Zoom/Pan
    private double pixelsPerCm = 8.0;
    private double panX = 0.0;
    private double panY = 0.0;

    // Odom-Parameter
    private volatile double cmPerTick = 325;
    private volatile double wheelBaseCm = 10.0;
    private volatile double kL = 1.0;
    private volatile double kR = 1.0;
    private volatile double headingOffsetRad = 0.0;

    // UI state for panning behavior
    private Point lastMouse;
    private boolean panning = false;

    // Initializes mouse interactions (wheel zoom + right-drag/shift-drag pan)
    public MapPanel() {
        setBackground(Color.WHITE);

        // Mouse wheel zoom centered at cursor position
        addMouseWheelListener(e -> {
            if (e.getPreciseWheelRotation() < 0) zoomAt(1.12, e.getPoint());
            else zoomAt(1.0 / 1.12, e.getPoint());
        });

        // Start/stop panning on right click or shift + left click
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                boolean panButton = SwingUtilities.isRightMouseButton(e) ||
                        (SwingUtilities.isLeftMouseButton(e) && e.isShiftDown());
                if (panButton) {
                    panning = true;
                    lastMouse = e.getPoint();
                }
            }
            @Override public void mouseReleased(MouseEvent e) {
                panning = false;
                lastMouse = null;
            }
        });

        // Update pan offsets while dragging
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseDragged(MouseEvent e) {
                if (!panning || lastMouse == null) return;
                int dx = e.getX() - lastMouse.x;
                int dy = e.getY() - lastMouse.y;
                panX += dx;
                panY += dy;
                lastMouse = e.getPoint();
                repaint();
            }
        });
    }

    // === API ===

    // Updates odometry parameters used for path reconstruction from ticks
    public void setOdomParams(double cmPerTick, double wheelBaseCm, double kL, double kR, double headingOffsetRad) {
        this.cmPerTick = cmPerTick;
        this.wheelBaseCm = wheelBaseCm;
        this.kL = kL;
        this.kR = kR;
        this.headingOffsetRad = headingOffsetRad;
    }

    // ABSOLUTE ticks rein (RAW speichern)
    // Adds a new absolute tick reading and triggers a full recomputation of the displayed path
    public synchronized void addRawTicks(int ticksL, int ticksR) {
        rawTicks.add(new TickSample(ticksL, ticksR));
        recomputeFromRawTicks();
    }

    // Rebuilds dispPath from scratch using rawTicks and current odometry parameters
    public synchronized void recomputeFromRawTicks() {
        dispPath.clear();
        if (rawTicks.isEmpty()) { repaint(); return; }

        // Start pose at origin with zero heading
        double x = 0.0, y = 0.0, th = 0.0;

        // For delta computation we need the previous absolute tick values
        int prevL = rawTicks.get(0).ticksL;
        int prevR = rawTicks.get(0).ticksR;

        // Add initial pose (including heading offset), so the path always has a starting marker
        dispPath.add(new Pose(x, y, normalize(th + headingOffsetRad)));

        // Integrate motion using differential drive kinematics and small-step approximation
        for (int i = 1; i < rawTicks.size(); i++) {
            TickSample cur = rawTicks.get(i);
            int dL = cur.ticksL - prevL;
            int dR = cur.ticksR - prevR;

            prevL = cur.ticksL;
            prevR = cur.ticksR;

            // Drift correction applied to tick deltas (calibration factors for left/right wheel)
            double sL = (dL * cmPerTick) * kL; // left traveled distance in cm
            double sR = (dR * cmPerTick) * kR; // right traveled distance in cm

            // Differential drive: forward displacement and heading change
            double ds  = 0.5 * (sR + sL); // center arc length
            double dth = (sR - sL) / wheelBaseCm; // rotation in radians

            // Midpoint integration improves accuracy over naive Euler integration
            double thMid = th + 0.5 * dth;
            x += ds * Math.cos(thMid);
            y += ds * Math.sin(thMid);
            th += dth;

            // Store pose with heading normalized and optional global heading offset applied
            dispPath.add(new Pose(x, y, normalize(th + headingOffsetRad)));
        }

        repaint();
    }

    // Clears both raw tick history and displayed path, and resets pan
    public synchronized void resetAll() {
        rawTicks.clear();
        dispPath.clear();
        panX = panY = 0.0;
        repaint();
    }

    // Convenience zoom helpers centered around the view center
    public void zoomIn()  { zoomAt(1.20, new Point(getWidth()/2, getHeight()/2)); }
    public void zoomOut() { zoomAt(1.0/1.20, new Point(getWidth()/2, getHeight()/2)); }

    // Resets zoom and pan to default view settings
    public void resetView() { pixelsPerCm = 8.0; panX = panY = 0.0; repaint(); }

    // Returns number of stored raw tick samples (thread-safe snapshot)
    public synchronized int rawCount() { return rawTicks.size(); }

    // === Drawing ===

    // Paints grid/axes, reconstructed path, and the robot's current heading arrow
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            drawGridAndAxes(g2);
            drawPath(g2);
            drawRobotHeading(g2);
        } finally {
            g2.dispose();
        }
    }

    // Draws a scalable grid with "nice" spacing plus X/Y axes and tick labels
    private void drawGridAndAxes(Graphics2D g2) {
        double targetPx = 80.0; // desired pixel spacing between grid lines
        double tickWorld = niceStep(targetPx / pixelsPerCm); // convert to a "nice" world step in cm

        double cx = getWidth()/2.0 + panX;
        double cy = getHeight()/2.0 + panY;

        // Visible world bounds (in cm) derived from current view transform
        double leftW  = -(cx) / pixelsPerCm;
        double rightW = (getWidth() - cx) / pixelsPerCm;
        double bottomW = -(getHeight() - cy) / pixelsPerCm;
        double topW    = (cy) / pixelsPerCm;

        // Draw grid lines with low alpha to stay unobtrusive
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(new Color(0,0,0,20));

        double xStart = Math.floor(leftW / tickWorld) * tickWorld;
        for (double x = xStart; x <= rightW; x += tickWorld) {
            Point2D p1 = worldToScreen(x, bottomW);
            Point2D p2 = worldToScreen(x, topW);
            g2.draw(new Line2D.Double(p1, p2));
        }

        double yStart = Math.floor(bottomW / tickWorld) * tickWorld;
        for (double y = yStart; y <= topW; y += tickWorld) {
            Point2D p1 = worldToScreen(leftW, y);
            Point2D p2 = worldToScreen(rightW, y);
            g2.draw(new Line2D.Double(p1, p2));
        }

        // Draw main axes (thicker and higher contrast)
        g2.setColor(new Color(0,0,0,140));
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new Line2D.Double(worldToScreen(leftW, 0), worldToScreen(rightW, 0)));
        g2.draw(new Line2D.Double(worldToScreen(0, bottomW), worldToScreen(0, topW)));

        // Draw tick markers and numeric labels on axes
        g2.setFont(getFont().deriveFont(12f));
        g2.setColor(new Color(0,0,0,180));

        for (double x = xStart; x <= rightW; x += tickWorld) {
            Point2D p = worldToScreen(x, 0);
            g2.draw(new Line2D.Double(p.getX(), p.getY()-4, p.getX(), p.getY()+4));
            if (Math.abs(x) > 1e-9) g2.drawString(formatTick(x), (float)p.getX()+2, (float)p.getY()-6);
        }
        for (double y = yStart; y <= topW; y += tickWorld) {
            Point2D p = worldToScreen(0, y);
            g2.draw(new Line2D.Double(p.getX()-4, p.getY(), p.getX()+4, p.getY()));
            if (Math.abs(y) > 1e-9) g2.drawString(formatTick(y), (float)p.getX()+6, (float)p.getY()-2);
        }


        // Axis labels near the positive ends
        g2.setFont(getFont().deriveFont(Font.BOLD, 14f));
        Point2D px = worldToScreen(rightW, 0);
        g2.drawString("X (cm)", (float)px.getX()-60, (float)px.getY()-10);
        Point2D py = worldToScreen(0, topW);
        g2.drawString("Y (cm)", (float)py.getX()+8, (float)py.getY()+18);

        // Draw origin marker
        Point2D o = worldToScreen(0,0);
        g2.fill(new Ellipse2D.Double(o.getX()-3, o.getY()-3, 6, 6));
        g2.setFont(getFont().deriveFont(12f));
        g2.drawString("0", (float)o.getX()+6, (float)o.getY()+14);
    }

    // Draws the reconstructed path polyline and start/end markers
    private void drawPath(Graphics2D g2) {
        List<Pose> local;
        synchronized (this) {
            if (dispPath.size() < 2) return;
            local = new ArrayList<>(dispPath);
        }

        // Path line style
        g2.setStroke(new BasicStroke(2.0f));
        g2.setColor(new Color(30, 60, 200, 180));

        // Build a Path2D in screen coordinates for efficient drawing
        Path2D path = new Path2D.Double();
        Point2D p0 = worldToScreen(local.get(0).x, local.get(0).y);
        path.moveTo(p0.getX(), p0.getY());
        for (int i = 1; i < local.size(); i++) {
            Point2D pi = worldToScreen(local.get(i).x, local.get(i).y);
            path.lineTo(pi.getX(), pi.getY());
        }
        g2.draw(path);

        // Start marker (green)
        g2.setColor(new Color(0, 140, 0, 220));
        g2.fill(new Ellipse2D.Double(p0.getX()-4, p0.getY()-4, 8, 8));

        // End marker (red)
        Pose last = local.get(local.size()-1);
        Point2D pe = worldToScreen(last.x, last.y);
        g2.setColor(new Color(200, 40, 40, 220));
        g2.fill(new Ellipse2D.Double(pe.getX()-4, pe.getY()-4, 8, 8));
    }

    // Draws an arrow indicating the robot's current heading at the last pose
    private void drawRobotHeading(Graphics2D g2) {
        Pose last;
        synchronized (this) {
            if (dispPath.isEmpty()) return;
            last = dispPath.get(dispPath.size()-1);
        }

        Point2D p = worldToScreen(last.x, last.y);
        double lenPx = 28.0;// arrow length in screen pixels


        // Convert heading to screen delta (note y-axis inversion on screen)
        double dx = Math.cos(last.th) * lenPx;
        double dy = -Math.sin(last.th) * lenPx; // Screen y invert

        // Draw the arrow shaft
        g2.setStroke(new BasicStroke(2.5f));
        g2.setColor(new Color(200, 40, 40, 220));
        g2.draw(new Line2D.Double(p.getX(), p.getY(), p.getX()+dx, p.getY()+dy));

        // Build a filled arrow head polygon
        double angle = Math.atan2(dy, dx);
        double a1 = angle + Math.toRadians(160);
        double a2 = angle - Math.toRadians(160);
        double hx1 = p.getX() + dx + 10*Math.cos(a1);
        double hy1 = p.getY() + dy + 10*Math.sin(a1);
        double hx2 = p.getX() + dx + 10*Math.cos(a2);
        double hy2 = p.getY() + dy + 10*Math.sin(a2);

        Path2D head = new Path2D.Double();
        head.moveTo(p.getX()+dx, p.getY()+dy);
        head.lineTo(hx1, hy1);
        head.lineTo(hx2, hy2);
        head.closePath();
        g2.fill(head);
    }

    // === World <-> Screen ===

    // Converts world coordinates (cm) to screen coordinates (pixels), applying zoom and pan
    private Point2D worldToScreen(double wx, double wy) {
        double cx = getWidth() / 2.0 + panX;
        double cy = getHeight() / 2.0 + panY;
        double sx = cx + wx * pixelsPerCm;
        double sy = cy - wy * pixelsPerCm;// invert y so positive world y points upward
        return new Point2D.Double(sx, sy);
    }

    // Zooms around a given anchor point, adjusting pan so the anchor stays fixed on screen
    private void zoomAt(double factor, Point anchor) {
        if (factor <= 0) return;

        double old = pixelsPerCm;
        double neu = clamp(old * factor, 1.0, 250.0); // clamp zoom to avoid extreme values


        double cx = getWidth()/2.0 + panX;
        double cy = getHeight()/2.0 + panY;

        // Convert anchor from screen space into world coordinates (using old scale)
        double wx = (anchor.x - cx) / old;
        double wy = (cy - anchor.y) / old;

        pixelsPerCm = neu;

        // Recompute pan so the same world point remains under the anchor after zoom
        double cx2 = getWidth()/2.0;
        double cy2 = getHeight()/2.0;

        panX = anchor.x - (cx2 + wx * neu);
        panY = anchor.y - (cy2 - wy * neu);

        repaint();
    }

    // Utility clamp for values within [lo, hi]
    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    // Normalizes an angle to the range (-pi, +pi], avoiding unbounded growth
    private static double normalize(double th) {
        return Math.atan2(Math.sin(th), Math.cos(th));
    }

    // Formats axis tick labels depending on magnitude for readable output
    private static String formatTick(double v) {
        if (Math.abs(v) >= 100) return String.format("%.0f", v);
        if (Math.abs(v) >= 10)  return String.format("%.1f", v);
        return String.format("%.2f", v);
    }

    // Chooses a "nice" grid step (1/2/5 * 10^n) close to the raw desired step
    private static double niceStep(double raw) {
        double exp = Math.pow(10, Math.floor(Math.log10(Math.max(raw, 1e-9))));
        double f = raw / exp;
        double nice;
        if (f < 1.5) nice = 1;
        else if (f < 3.5) nice = 2;
        else if (f < 7.5) nice = 5;
        else nice = 10;
        return nice * exp;
    }
}