import javax.swing.*;
import java.awt.*;

// Main application window providing the graphical user interface
// to control and monitor the Mars Rover
public class ControlFrame extends JFrame {

    // Text area used to display console output and status messages
    private JTextArea consoleArea;

    // Constructs and initializes the complete control window UI
    public ControlFrame() {
        super("Mars Rover Control");

        // Configure basic frame properties
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 500);
        setLayout(new BorderLayout(10, 10));

        // ===== Left panel: legend and orientation hints =====

        // Container for the left-side legend panel
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(Color.white);
        leftPanel.setPreferredSize(new Dimension(140,0));
        leftPanel.setBorder(BorderFactory.createMatteBorder(0,0,0,1,Color.LIGHT_GRAY));

        // Panel holding legend labels for left/right orientation
        JPanel LegendePanel = new JPanel(new BorderLayout());
        LegendePanel.setBackground(Color.white);
        LegendePanel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        // Label indicating left direction
        JLabel LegendeLabel_left = new JLabel("- Links", SwingConstants.LEFT);
        // Label indicating right direction
        JLabel LegendeLabel_right = new JLabel("+ Rechts,", SwingConstants.RIGHT);

        // Add legend labels to the legend panel
        LegendePanel.add(LegendeLabel_left, BorderLayout.WEST);
        LegendePanel.add(LegendeLabel_right,  BorderLayout.EAST);

        // Add empty filler panel and legend panel to the left panel
        leftPanel.add(new JPanel(), BorderLayout.CENTER);
        leftPanel.add(LegendePanel, BorderLayout.NORTH);

        // Add empty filler panel and legend panel to the left panel
        add(leftPanel, BorderLayout.WEST);

        // ===== Center panel: console output =====

        // Main center panel containing the console
        JPanel centerPanel = new JPanel(new BorderLayout(0,100));
        centerPanel.setBackground(Color.white);

        // Panel wrapping the console area with a titled border
        JPanel consolePanel = new JPanel(new BorderLayout());
        consolePanel.setPreferredSize(new Dimension(500,400));
        consolePanel.setBorder(BorderFactory.createTitledBorder("Console"));

        // Text area displaying log messages from the rover and system
        consoleArea = new JTextArea();
        consoleArea.setEditable(false);

        // Scroll pane enabling vertical scrolling of console output
        JScrollPane consoleScroll= new JScrollPane(consoleArea);
        consoleScroll.setSize(500,400);
        consoleScroll.createVerticalScrollBar();
        consoleScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        consoleScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        // Add scrollable console to its panel
        consolePanel.add(consoleScroll, BorderLayout.CENTER);

        // Add console panel to the center of the frame
        centerPanel.add(consolePanel, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // ===== Right panel: task controls =====

        // Panel containing task buttons arranged vertically
        JPanel taskPanel = new JPanel();
        taskPanel.setLayout(new GridLayout(0, 1, 10, 10));
        taskPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        taskPanel.setPreferredSize(new Dimension(200, 0));

        // Non-editable text field acting as a header for task buttons
        JTextField tasksField = new JTextField("Tasks");
        tasksField.setEditable(false);
        tasksField.setHorizontalAlignment(JTextField.CENTER);
        tasksField.setFont(tasksField.getFont().deriveFont(Font.BOLD));
        taskPanel.add(tasksField);

        // Create and add control buttons
        JButton btnConnection = createButton("Test Connection");
        taskPanel.add(btnConnection);
        JButton btnLaser = createButton("Lasermap");
        taskPanel.add(btnLaser);
        JButton btnDriveto = createButton("Drive to");
        taskPanel.add(btnDriveto);
        JButton btnLabyinth = createButton("Navigate Maze");
        taskPanel.add(btnLabyinth);
        JButton btnStopBot = createButton("Stop Bot");
        taskPanel.add(btnStopBot);
        // ===== Button action listeners =====

        // Tests the connection to the rover
        btnConnection.addActionListener(e -> {
            Sender.checkConnection();
        });

        // Starts a laser scan operation
        btnLaser.addActionListener(e -> {
            Sender.startLaserScan();
        });

        // Opens the "Drive To" control panel
        btnDriveto.addActionListener(e -> {
            new DriveToPanel(btnDriveto);
        });

        // Starts autonomous maze navigation
        btnLabyinth.addActionListener(e -> {
            Sender.startNavigateMaze();
        });

        // Immediately stops all rover movement
        btnStopBot.addActionListener(e -> {
            Sender.sendStopMovMessage();
        });

        // Attach task panel to the right side of the frame
        add(taskPanel, BorderLayout.EAST);

        // Center the window on screen and display it
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // Creates a standardized JButton with common visual settings
    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        return button;
    }


    // Appends a line of text to the console area in a thread-safe way
    public void appendToConsole(String text) {
        SwingUtilities.invokeLater(() -> {
            consoleArea.append(text +"\n");
            consoleArea.setCaretPosition(consoleArea.getDocument().getLength());
        });
    }

}
