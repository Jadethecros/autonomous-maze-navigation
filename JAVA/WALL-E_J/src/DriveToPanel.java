import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;


// Panel that collects "drive to" parameters (degree + distance) from the user
// and sends the corresponding command to the rover via Sender
public class DriveToPanel extends JPanel {
    // Label shown next to the degree input field
    private JLabel degreeLabel;
    // Label shown next to the distance input field
    private JLabel distanceLabel;
    // Input field for the target degree (integer formatted)
    private JFormattedTextField tfdegree;
    // Input field for the target distance (integer formatted)
    private JFormattedTextField tfdistance;
    // Reference to the "Drive to" button (used as parent component for dialogs)
    private JButton btnDriveTo;

    // Creates the input UI, shows a confirm dialog, validates input, then triggers Sender.driveTo(...)
    public DriveToPanel(JButton btnDriveto){
        this.btnDriveTo = btnDriveto;

        // Integer-only number format (no thousands separators)
        NumberFormat intFormat = NumberFormat.getIntegerInstance();
        intFormat.setGroupingUsed(false);

        // Create formatted input fields using integer format
        tfdegree = new JFormattedTextField(intFormat);
        degreeLabel = new JLabel("Degree");
        distanceLabel = new JLabel("Distance :");
        tfdistance = new JFormattedTextField(intFormat);

        // Set visible width of the input fields
        tfdistance.setColumns(4);
        tfdegree.setColumns(4);

        // Arrange labels and fields in a 2-column grid
        this.setLayout(new GridLayout(0,2));

        // Add components to the panel in label-field order
        this.add(degreeLabel);
        this.add(tfdegree);
        this.add(distanceLabel);
        this.add(tfdistance);

        // Show the panel inside a confirm dialog and wait for user decision
        int result = JOptionPane.showConfirmDialog(
                btnDriveto,
                this,
                "Drive to",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        // Abort if the user cancels the dialog
        if (result != JOptionPane.OK_OPTION) {return;}

        // Validate that both input values are present
        if (!checkInput()) {
            JOptionPane.showMessageDialog(btnDriveto, "Bitte beide Werte eingeben.");
            return;
        }

        // Read integer values from the formatted fields
        int degree = ((Number) tfdegree.getValue()).intValue();
        int distance = ((Number) tfdistance.getValue()).intValue();

        // Send the command to the rover
        Sender.driveTo(degree, distance);


    }
    // Returns true only if both input fields currently contain a value
    public boolean checkInput(){
        return !(tfdegree.getValue() == null || tfdistance.getValue() == null);
    }
}
