import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LaserScanData {

    // Internal list storing all scan points of a laser scan
    private final List<ScanPoint> scanPoints = new ArrayList<>();

    // Adds a single ScanPoint to the scan data set
    public void add(ScanPoint scanPoint) {
        scanPoints.add(scanPoint);
    }

    // Returns an unmodifiable view of the stored scan points
    // to prevent external modification of the internal list
    public List<ScanPoint> getScanPoints() {
        return Collections.unmodifiableList(scanPoints);
    }

    // Computes and returns the maximum distance found
    // among all stored scan points
    public double getMaxDistance() {
        double max = 1.0;
        for (ScanPoint point : scanPoints) {
            if(point.distance() > max){
                max = point.distance();
            }
        }
        return max;
    }
}
