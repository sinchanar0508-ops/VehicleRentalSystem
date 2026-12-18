package vehiclerental;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Application entry point for the Vehicle Rental System.
 */
public class Main {

    /**
     * Launches the Vehicle Rental System GUI on the Swing Event Dispatch Thread.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing Look and Feel if system LAF is unavailable.
        }

        SwingUtilities.invokeLater(() -> {
            RentalSystemGUI gui = new RentalSystemGUI();
            gui.setVisible(true);
        });
    }
}
