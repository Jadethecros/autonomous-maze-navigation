
// Immutable data record representing a single laser scan measurement
public record ScanPoint(double degree, double distance) {
     // Angle of the scan ray in degrees (relative to the robot's reference direction)
     // Measured distance at the given angle  in millimeters
}
