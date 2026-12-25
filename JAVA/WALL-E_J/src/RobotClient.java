import java.io.*;
import java.net.Socket;

// Simple TCP client responsible for establishing the connection to the robot
// and providing buffered reader/writer access for line-based communication
public class RobotClient {

    // TCP socket used for communication with the robot (e.g. via Telnet on port 23)
    private static Socket socket;

    // Writer for sending text-based commands to the robot
    private static BufferedWriter writer;

    // Reader for receiving text-based messages from the robot
    private static BufferedReader reader;


    // Establishes a TCP connection to the robot and initializes I/O streams
    public static void connect() {
        try {

            // Connect to the robot (localhost used here, typically via NetworkDelayer or direct bot IP)
            socket = new Socket("127.0.0.1", 23);

            // Set a read timeout to avoid blocking forever
            socket.setSoTimeout(30000);

            // Initialize buffered character streams for line-based communication
            writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    // Sends a single line to the robot, terminated with CRLF as required by the protocol
    public static void sendLine(String line) throws IOException {
        writer.write(line);
        writer.write("\r\n");
        writer.flush();
    }

    // Returns the buffered reader used to receive messages from the robot
    public static BufferedReader getReader(){
        return reader;
    }


    // Returns the buffered writer used to send messages to the robot
    public static BufferedWriter getWriter(){
        return writer;
    }



}