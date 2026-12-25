import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;


// Message receiver that reads lines from the RobotClient connection,
// dispatches them via regex-based handlers, and updates GUI components accordingly
public class Receiver {

    // Functional interface for mapping a command pattern to a handler method
    @FunctionalInterface
    public interface CommandHandler {
        void handle(String args);
    }

    // Reference to the main control UI (used for console output)
    private ControlFrame controlFrame;

    // Reference to the map UI (used for tick-based path updates)
    private MapFrame mapFrame;

    // Maps regex patterns (keys) to handler methods (values)
    private final Map<String, CommandHandler> handlerMap;

    // Creates the receiver and registers all supported message patterns and handlers
    public Receiver(ControlFrame controlFrame, MapFrame mapFrame) {
        this.controlFrame = controlFrame;

        // Initialize handler map
        this.mapFrame = mapFrame;
        handlerMap = new HashMap<String, CommandHandler>();

        // Regex patterns as keys, handler methods as values

        // Console log messages start with '#'
        String logConsole = "^#.*";
        handlerMap.put(logConsole, this::onLogConsoleMsg);

        // Laser scan sample lines start with 'L'
        String laserScanResults = "^L.*";
        handlerMap.put(laserScanResults, this::onLaserMsg);

        // Position estimate message now uses ticks instead of x,y,theta: P(...)
        String estimatedPos = "^P.*";
        handlerMap.put(estimatedPos, this::onEstPosMsg);

        // Stop receiving marker
        String stopReceiving = "!END";
        handlerMap.put(stopReceiving, this::onStopRecMsg);

        // Laser scan finished marker
        String stopLaserScan = "!L";
        handlerMap.put(stopLaserScan, this::onLaserEndMsg);

        // DriveTo confirmation marker
        String driveToConfirm = "OD";
        handlerMap.put(driveToConfirm, this::onDriveToConfirm);
    }

    // Handles a confirmation message for a DriveTo command
    private void onDriveToConfirm(String args){
        System.out.println("DriveTo Message Confirmed!");
    }

    // Handles console log messages by stripping the leading '#' and appending to the GUI console
    private void onLogConsoleMsg(String args) {
        String stripped = args.replaceFirst("#", "");
        controlFrame.appendToConsole(stripped);
        System.out.println(stripped);
    }

    // If the robot sends a string beginning with 'L', it is a laser scan sample for the LaserMap
    // e.g. L(13.05,9.054)
    private void onLaserMsg(String args) {

        // Extract laser scan values: degree, distance
        double degree, distance;
        String[] laserScanResultStr = args.replaceAll("[L()]", "").split(",", 2);
        degree = Double.parseDouble(laserScanResultStr[0]);
        distance = Double.parseDouble(laserScanResultStr[1]);

        // Write the values to the CSV file
        LaserScanFile.writeLaserLine(degree + "," + distance);
        System.out.println("Degree: " + degree + ", Distance: " + distance);
    }


    // If the robot sends stopLaserScan ("!L"), the LaserMap is opened using the collected scan.csv data
    private void onLaserEndMsg(String args){

        System.out.println("LASER SCAN COMPLETED");
        System.out.println("open laser scan  map...");

        // Read scan data from file and open a visualization window
        LaserScanData laserScanData = LaserScanFile.getLaserScanData();
        LaserMap laserMap = new LaserMap(laserScanData);

    }

    // Handles tick update messages (P(...)) and forwards them to the MapFrame for path reconstruction
    private void onEstPosMsg(String args) {

        // Parse ticks from message string
        String[] ticksStr = args.replaceAll("[P()]", "").split(",", 2);
        int ticksL = Integer.parseInt(ticksStr[0]);
        int ticksR = Integer.parseInt(ticksStr[1]);

        // Forward ticks to map frame; right ticks are negated to match the chosen coordinate convention
        mapFrame.onTicksUpdate(ticksL, -ticksR);

    }

    // Handles stop receiving marker messages (e.g., end of transmission)
    private void onStopRecMsg(String args) {
        System.out.println(args);
    }

    // Receives one line from the robot and dispatches it to the first matching handler
    public void recieveMsg() throws IOException {

        // Read one full line from the socket/stream
        String line = RobotClient.getReader().readLine();

        // Normalize whitespace and ignore empty lines
        line = line.trim();
        if (line.isEmpty()) return;

        // Match the incoming line against all registered regex patterns and invoke the corresponding handler
        for (var e : handlerMap.entrySet()) {
            if (Pattern.compile(e.getKey()).matcher(line).matches()) {
                e.getValue().handle(line);
            }
        }
    }




}
