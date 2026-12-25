import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;


// Utility class for writing, reading, and parsing laser scan data stored in a CSV file
public class LaserScanFile {
    // Writer used to append laser scan lines to the CSV file
    private static BufferedWriter writer;
    // Reader used to read laser scan lines from the CSV file
    private static BufferedReader reader;
    // Path to the CSV file containing the laser scan data
    private static final Path file = Path.of("scan.csv");

    // Writer used to append laser scan lines to the CSV file
    public static void writeLaserLine(String line) {
        try {
            if (writer == null) writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8);
            writer.write(line);
            writer.newLine();
            writer.flush();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }
    // Reads and returns a single line of laser scan data from the CSV file
    public static String readLaserLine() {
        try {
            if (reader == null) reader = Files.newBufferedReader(file, StandardCharsets.UTF_8);
            return reader.readLine();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    // Parses a CSV line and extracts the degree and distance values
    public static double[] getLaserLine(String line){
        String[] splitLaserDataStr = line.split(",", 2);
        double degree = Double.parseDouble(splitLaserDataStr[0]);
        double distance = Double.parseDouble(splitLaserDataStr[1]);
        return new double[] {degree, distance};
    }

    // Reads the entire scan.csv file and returns the data as a LaserScanData object
    public static LaserScanData getLaserScanData(){
        LaserScanData scan = new LaserScanData();
        String line;

        while ((line = readLaserLine()) != null){
            double[] laserValues = getLaserLine(line);
            ScanPoint point = new ScanPoint(laserValues[0], laserValues[1]);
            scan.add(point);
        }
        return scan;
    }


}
