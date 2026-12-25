import javax.swing.*;
import java.io.IOException;

// Application entry point that initializes the GUI, establishes the robot connection,
// and continuously receives messages from the rover
public class Main {
    // Starts the application: connects to the robot, creates UI windows, and runs the receive loop

    public static void main(String[] args) {


        // Establish initial connection to the robot/server
        RobotClient.connect();


        // Create the map window instance (used to visualize scan/position data)
        MapFrame mapFrame = new MapFrame();

        // Show the map window on the Swing Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(()->mapFrame.setVisible(true));

        // Create and show the main control window (contains buttons + console output)
        ControlFrame controlFrame = new ControlFrame();

        // Create the receiver that processes incoming messages and updates the UI
        Receiver receiver = new Receiver(controlFrame, mapFrame);

        // Main receive loop: continuously read messages from the robot connection
        while(true){
            try {
                // Receive and handle one message (blocking call, depending on implementation)
                receiver.recieveMsg();
            } catch (IOException e) {
                // Log an error if message receiving fails
                System.out.println("Error while receiving");

            }

        }

    }
}