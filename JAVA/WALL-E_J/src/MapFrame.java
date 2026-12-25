
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

// Main window that visualizes the robot path based on odometry ticks
// and provides controls to tune odometry parameters interactively
public class MapFrame extends JFrame {

    // Panel responsible for drawing the robot path and map
    private final MapPanel mapPanel = new MapPanel();

    //Sliders to adjust the approximated Position of the Bot due to slightly wrong measured ticks by the Robot
    private final JSlider kLSlider = new JSlider(80, 120, 100);    // 0.80..1.20
    private final JSlider kRSlider = new JSlider(80, 120, 100);    // 0.80..1.20
    private final JSlider cmPerTickSlider = new JSlider(10, 80, 33); // 0.10..0.80 (Skalierung /100)
    private final JSlider wheelBaseSlider = new JSlider(6, 20, 10);  // 6..20 cm
    private final JSlider headingOffSlider = new JSlider(-180, 180, 0); // deg

    // Label showing the number of raw tick updates received
    private final JLabel infoLabel = new JLabel("RAW: 0");

    // Constructs the map window, initializes layout, and applies default parameters
    public MapFrame() {
        super("Robot Map (Ticks → Pfad)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(mapPanel, BorderLayout.CENTER);
        add(buildControls(), BorderLayout.SOUTH);

        setSize(1100, 750);
        setLocationRelativeTo(null);

        applyAndRecompute();
    }
    //Adds the name, action to the buttons and sliders.
    // Adds Buttons and Sliders to Jpanel p and returns p
    private JPanel buildControls() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        int row = 0;

        // Panel holding all control buttons
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(new JButton(new AbstractAction("Zoom +") {
            @Override public void actionPerformed(ActionEvent e) { mapPanel.zoomIn(); }
        }));
        buttons.add(new JButton(new AbstractAction("Zoom -") {
            @Override public void actionPerformed(ActionEvent e) { mapPanel.zoomOut(); }
        }));
        buttons.add(new JButton(new AbstractAction("View Reset") {
            @Override public void actionPerformed(ActionEvent e) { mapPanel.resetView(); }
        }));
        buttons.add(new JButton(new AbstractAction("Path Reset") {
            @Override public void actionPerformed(ActionEvent e) {
                mapPanel.resetAll();
                infoLabel.setText("RAW: 0");
            }
        }));
        buttons.add(new JButton(new AbstractAction("Recompute Path") {
            @Override public void actionPerformed(ActionEvent e) { mapPanel.recomputeFromRawTicks(); }
        }));
        buttons.add(infoLabel);

        c.gridx = 0; c.gridy = row++; c.gridwidth = 4;
        p.add(buttons, c);
        c.gridwidth = 1;


        // Slider rows for odometry tuning parameters
        addSliderRow(p, row++, "kL (Left gain)", kLSlider, "1.00", v -> applyAndRecompute());
        addSliderRow(p, row++, "kR (Right gain)", kRSlider, "1.00", v -> applyAndRecompute());

        addSliderRow(p, row++, "cmPerTick", cmPerTickSlider, "0.33", v -> applyAndRecompute());
        addSliderRow(p, row++, "wheelBase (cm)", wheelBaseSlider, "10", v -> applyAndRecompute());

        addSliderRow(p, row++, "Heading offset (deg)", headingOffSlider, "0°", v -> applyAndRecompute());

        return p;
    }

    // Functional interface for slider change callbacks
    private interface OnSliderChange { void run(int value); }

    //Adds Sliders to the Rows, and ActionListeners
    private void addSliderRow(JPanel p, int row, String label, JSlider slider, String initialText, OnSliderChange onChange) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 6, 2, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel l = new JLabel(label);
        JLabel val = new JLabel(initialText);


        //Sets the action to perform and the value for kSlider, cmPerTicks, wheelBaseSlider
        // depending on the slider type
        slider.addChangeListener(e -> {
            int v = slider.getValue();
            if (slider == kLSlider || slider == kRSlider) val.setText(String.format("%.2f", v / 100.0));
            else if (slider == cmPerTickSlider) val.setText(String.format("%.2f", v / 100.0));
            else if (slider == wheelBaseSlider) val.setText(String.valueOf(v));
            else val.setText(v + "°");
            onChange.run(v);
        });

        c.gridx = 0; c.gridy = row; c.weightx = 0;
        p.add(l, c);

        c.gridx = 1; c.gridy = row; c.weightx = 1;
        p.add(slider, c);

        c.gridx = 2; c.gridy = row; c.weightx = 0;
        p.add(val, c);
    }

    //Get the values of the Sliders to adjust the Path of the Bot
    private void applyAndRecompute() {

        // kL/kR gets multiplied with the left/right ticks sent by the Robot
        double kL = kLSlider.getValue() / 100.0;
        double kR = kRSlider.getValue() / 100.0;

        //cmPerTicks projects the ticks measured to the real world distance in cm
        double cmPerTick = cmPerTickSlider.getValue() / 100.0;

        //wheelBaseCm ist the value of the distance between the two wheels
        double wheelBaseCm = wheelBaseSlider.getValue();

        //headingOffRad changes the value the Bot is facing on the map
        double headingOffRad = Math.toRadians(headingOffSlider.getValue());

        mapPanel.setOdomParams(cmPerTick, wheelBaseCm, kL, kR, headingOffRad);

        //recalculate the predicated Path without changing the ticks recieved by the robot
        mapPanel.recomputeFromRawTicks();
    }

    //gets called from Reciever onEstPosMsg() if a new tickupdate is recieved
    public void onTicksUpdate(int ticksL, int ticksR) {
        if (SwingUtilities.isEventDispatchThread()) {
            mapPanel.addRawTicks(ticksL, ticksR);
            infoLabel.setText("RAW: " + mapPanel.rawCount());
        } else {
            SwingUtilities.invokeLater(() -> {
                mapPanel.addRawTicks(ticksL, ticksR);
                infoLabel.setText("RAW: " + mapPanel.rawCount());
            });
        }
    }
}