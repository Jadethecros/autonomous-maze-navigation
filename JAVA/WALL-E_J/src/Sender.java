import java.io.IOException;


// Utility class responsible for sending high-level control commands
// from the GUI to the robot via the RobotClient connection
public class Sender {

    // Commands that can be sent to the robot
    // The robot firmware must be able to interpret and execute these commands
    private static final String laserScanStartMsg = "STARTL";
    private static final String navigateMazeStartMsg = "STARTM";
    private static final String driveToMsg = "DRIVETO";
    private static final String connectionTest = "CONOK";
    private static final String stopMsg = "BOTSTOP";

    // Sends the command to start a laser scan
    public static void startLaserScan(){
        try {
            RobotClient.sendLine(laserScanStartMsg);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    // Sends a connection test command to verify communication with the robot
    public static void checkConnection(){
         try {
              RobotClient.sendLine(connectionTest);
         } catch (IOException e) {
             System.out.println("Message: "  + connectionTest + "couldnt be sent!");
              throw new RuntimeException(e);
         }
    }

    // Sends the command to start autonomous maze navigation
    public static void startNavigateMaze(){
        try {
            RobotClient.sendLine(navigateMazeStartMsg);
        } catch (IOException e) {
            System.out.println("Message: "  + navigateMazeStartMsg + "couldnt be sent!");
            throw new RuntimeException(e);
        }

    }

    // Sends a DriveTo command with target angle (degree) and distance
    public static void driveTo(int degree, int distance){
        // Format: DRIVETO(degree,distance)
        String message = String.format("%s(%d,%d)", driveToMsg, degree, distance);
        try {
            RobotClient.sendLine(message);
        } catch (IOException e) {
            System.out.println("Message: "  + message + "couldnt be sent!");
            throw new RuntimeException(e);
        }

    }

    // Sends an stop command to immediately halt robot movement
    public static void sendStopMovMessage(){
        try {
            RobotClient.sendLine(stopMsg);
        } catch (IOException e) {
            System.out.println("Message: "  + stopMsg + "couldnt be sent!");
            throw new RuntimeException(e);
        }
    }
}
