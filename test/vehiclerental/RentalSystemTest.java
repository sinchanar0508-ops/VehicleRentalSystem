package vehiclerental;

import java.awt.Component;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Automated verification suite covering all 10 required test cases,
 * confirm/cancel workflows, daily price auto-display, and screenshot capture.
 */
public class RentalSystemTest {

    private static class RecordedDialog {
        final String title;
        final String message;
        final int messageType;

        RecordedDialog(String title, String message, int messageType) {
            this.title = title;
            this.message = message;
            this.messageType = messageType;
        }
    }

    private static class MockDialogHandler implements RentalSystemGUI.DialogHandler {
        final List<RecordedDialog> messages = new ArrayList<>();
        int nextConfirmResponse = JOptionPane.YES_OPTION;

        @Override
        public void showMessage(Component parent, String message, String title, int messageType) {
            messages.add(new RecordedDialog(title, message, messageType));
        }

        @Override
        public int showConfirm(Component parent, String message, String title) {
            messages.add(new RecordedDialog(title, message, JOptionPane.QUESTION_MESSAGE));
            return nextConfirmResponse;
        }

        void clear() {
            messages.clear();
        }

        RecordedDialog last() {
            return messages.isEmpty() ? null : messages.get(messages.size() - 1);
        }
    }

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        final boolean captureScreenshots = args.length > 0 && "--screenshots".equals(args[0]);

        SwingUtilities.invokeAndWait(() -> {
            RentalSystemGUI gui = new RentalSystemGUI();
            MockDialogHandler dialogs = new MockDialogHandler();
            gui.setDialogHandler(dialogs);
            gui.doLayout();
            gui.validate();

            try {
                if (captureScreenshots) {
                    new File("screenshots").mkdirs();
                    gui.setVisible(true);
                    gui.toFront();
                    gui.validate();
                    saveWindowScreenshot(gui, "screenshots/01-initial-dashboard.png");
                }

                // Test Case 1: Car for 3 days = ₹6,000
                runValidCalculationTest(
                        "Test 1: Car for 3 days = ₹6,000",
                        gui, dialogs,
                        "Aarav Sharma", "Car", "3",
                        "₹2,000 / day", "₹6,000", 6000L
                );

                if (captureScreenshots) {
                    saveWindowScreenshot(gui, "screenshots/02-calculated-car-3days.png");
                }

                // Extra check: Confirm booking workflow
                dialogs.clear();
                dialogs.nextConfirmResponse = JOptionPane.YES_OPTION;
                gui.getConfirmButton().doClick();
                assertTrue("Confirm updates status to Confirmed",
                        "Confirmed".equals(gui.getStatusBadgeLabel().getText()));
                assertTrue("Confirm shows JOptionPane info dialog with customer, vehicle, duration, and total",
                        dialogs.last() != null
                                && dialogs.last().messageType == JOptionPane.INFORMATION_MESSAGE
                                && dialogs.last().message.contains("Aarav Sharma")
                                && dialogs.last().message.contains("Car")
                                && dialogs.last().message.contains("3 days")
                                && dialogs.last().message.contains("₹6,000"));

                if (captureScreenshots) {
                    saveWindowScreenshot(gui, "screenshots/03-confirmed-booking.png");
                }

                // Test Case 2: Bike for 2 days = ₹1,000
                runValidCalculationTest(
                        "Test 2: Bike for 2 days = ₹1,000",
                        gui, dialogs,
                        "Priya Patel", "Bike", "2",
                        "₹500 / day", "₹1,000", 1000L
                );

                // Extra check: Cancel booking workflow
                dialogs.clear();
                dialogs.nextConfirmResponse = JOptionPane.NO_OPTION;
                gui.getConfirmButton().doClick();
                assertTrue("Cancel updates status to Cancelled",
                        "Cancelled".equals(gui.getStatusBadgeLabel().getText()));

                // Test Case 3: SUV for 2 days = ₹7,000
                runValidCalculationTest(
                        "Test 3: SUV for 2 days = ₹7,000",
                        gui, dialogs,
                        "Rohan Verma", "SUV", "2",
                        "₹3,500 / day", "₹7,000", 7000L
                );

                // Test Case 4: Van for 4 days = ₹10,000
                runValidCalculationTest(
                        "Test 4: Van for 4 days = ₹10,000",
                        gui, dialogs,
                        "Sneha Iyer", "Van", "4",
                        "₹2,500 / day", "₹10,000", 10000L
                );

                // Test Case 5: Empty customer name should show an error
                runValidationErrorTest(
                        "Test 5: Empty customer name shows error",
                        gui, dialogs,
                        "   ", "Car", "3",
                        "Customer name cannot be empty"
                );

                // Test Case 6: Empty duration should show an error
                runValidationErrorTest(
                        "Test 6: Empty duration shows error",
                        gui, dialogs,
                        "Aarav Sharma", "Car", "",
                        "Rental duration cannot be empty"
                );

                // Test Case 7: Negative duration should show an error
                runValidationErrorTest(
                        "Test 7: Negative duration shows error",
                        gui, dialogs,
                        "Aarav Sharma", "Car", "-4",
                        "Negative numbers and zero are not allowed"
                );

                // Test Case 8: Zero duration should show an error
                runValidationErrorTest(
                        "Test 8: Zero duration shows error",
                        gui, dialogs,
                        "Aarav Sharma", "Car", "0",
                        "Negative numbers and zero are not allowed"
                );

                // Test Case 9: Invalid text in duration should show an error
                runValidationErrorTest(
                        "Test 9: Invalid text in duration shows error",
                        gui, dialogs,
                        "Aarav Sharma", "Car", "abc",
                        "Invalid rental duration"
                );

                // Extra validation: Unselected vehicle should show an error
                runValidationErrorTest(
                        "Extra Test: Unselected vehicle shows error",
                        gui, dialogs,
                        "Aarav Sharma", null, "3",
                        "Please select a vehicle"
                );

                // Test Case 10: Reset button should clear all fields
                gui.getCustomerNameField().setText("Kiran Mehta");
                selectVehicleByName(gui, "SUV");
                gui.getDurationField().setText("5");
                gui.getCalculateButton().doClick();
                gui.getResetButton().doClick();
                assertTrue("Test 10: Reset clears all fields and details",
                        gui.getCustomerNameField().getText().isEmpty()
                                && gui.getDurationField().getText().isEmpty()
                                && gui.getVehicleComboBox().getSelectedIndex() == 0
                                && "--".equals(gui.getDailyPriceValueLabel().getText())
                                && "--".equals(gui.getDetailCustomerLabel().getText())
                                && "--".equals(gui.getDetailVehicleLabel().getText())
                                && "--".equals(gui.getDetailDailyPriceLabel().getText())
                                && "--".equals(gui.getDetailDurationLabel().getText())
                                && "--".equals(gui.getDetailTotalAmountLabel().getText())
                                && gui.getCurrentRental() == null);

                gui.dispose();
            } catch (Exception ex) {
                ex.printStackTrace();
                failed++;
            }
        });

        System.out.println("==========================================");
        System.out.printf("Test Summary: %d passed, %d failed%n", passed, failed);
        System.out.println("==========================================");

        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void runValidCalculationTest(
            String testName,
            RentalSystemGUI gui,
            MockDialogHandler dialogs,
            String customerName,
            String vehicleName,
            String durationText,
            String expectedDailyPriceLabel,
            String expectedTotalText,
            long expectedTotalValue) {

        gui.getResetButton().doClick();
        dialogs.clear();

        gui.getCustomerNameField().setText(customerName);
        selectVehicleByName(gui, vehicleName);
        assertTrue(testName + " (daily price auto-display)",
                expectedDailyPriceLabel.equals(gui.getDailyPriceValueLabel().getText()));

        gui.getDurationField().setText(durationText);
        gui.getCalculateButton().doClick();

        boolean ok = dialogs.messages.isEmpty()
                && gui.getCurrentRental() != null
                && gui.getCurrentRental().getTotalAmount() == expectedTotalValue
                && expectedTotalText.equals(gui.getDetailTotalAmountLabel().getText())
                && customerName.equals(gui.getDetailCustomerLabel().getText())
                && vehicleName.equals(gui.getDetailVehicleLabel().getText());

        assertTrue(testName, ok);
    }

    private static void runValidationErrorTest(
            String testName,
            RentalSystemGUI gui,
            MockDialogHandler dialogs,
            String customerName,
            String vehicleName,
            String durationText,
            String expectedErrorSubstring) {

        gui.getResetButton().doClick();
        dialogs.clear();

        gui.getCustomerNameField().setText(customerName);
        if (vehicleName == null) {
            gui.getVehicleComboBox().setSelectedIndex(0);
        } else {
            selectVehicleByName(gui, vehicleName);
        }
        gui.getDurationField().setText(durationText);
        gui.getCalculateButton().doClick();

        RecordedDialog last = dialogs.last();
        boolean ok = last != null
                && last.messageType == JOptionPane.ERROR_MESSAGE
                && last.message.contains(expectedErrorSubstring)
                && gui.getCurrentRental() == null
                && "--".equals(gui.getDetailTotalAmountLabel().getText());

        assertTrue(testName, ok);
    }

    private static void selectVehicleByName(RentalSystemGUI gui, String name) {
        for (int i = 0; i < gui.getVehicleComboBox().getItemCount(); i++) {
            Object item = gui.getVehicleComboBox().getItemAt(i);
            if (item instanceof Vehicle && ((Vehicle) item).getName().equals(name)) {
                gui.getVehicleComboBox().setSelectedIndex(i);
                return;
            }
        }
        throw new IllegalArgumentException("Vehicle not found in dropdown: " + name);
    }

    private static void assertTrue(String label, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + label);
        } else {
            failed++;
            System.err.println("[FAIL] " + label);
        }
    }

    private static void saveWindowScreenshot(RentalSystemGUI gui, String outputPath) throws Exception {
        int width = gui.getWidth();
        int height = gui.getHeight();
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        gui.paintAll(g2d);
        g2d.dispose();
        ImageIO.write(image, "png", new File(outputPath));
        System.out.println("[INFO] Saved screenshot: " + outputPath);
    }
}
