package vehiclerental;

/**
 * Encapsulates rental calculation, input validation, and booking details.
 */
public class Rental {

    /**
     * Represents the lifecycle status of a rental booking.
     */
    public enum Status {
        CALCULATED("Calculated (Ready to Confirm)"),
        CONFIRMED("Confirmed"),
        CANCELLED("Cancelled");

        private final String displayText;

        Status(String displayText) {
            this.displayText = displayText;
        }

        public String getDisplayText() {
            return displayText;
        }
    }

    private final String customerName;
    private final Vehicle vehicle;
    private final int durationDays;
    private final long totalAmount;
    private Status status;

    /**
     * Creates a new Rental booking after validating all inputs and computing the total.
     *
     * @param customerName name of the customer
     * @param vehicle      selected vehicle
     * @param durationDays number of rental days (must be positive)
     */
    public Rental(String customerName, Vehicle vehicle, int durationDays) {
        this.customerName = validateCustomerName(customerName);
        if (vehicle == null) {
            throw new IllegalArgumentException("Please select a vehicle.");
        }
        if (durationDays <= 0) {
            throw new IllegalArgumentException("Rental duration must be a positive integer greater than 0.");
        }
        this.vehicle = vehicle;
        this.durationDays = durationDays;
        this.totalAmount = calculateTotalAmount(vehicle, durationDays);
        this.status = Status.CALCULATED;
    }

    /**
     * Validates the customer name and returns the trimmed value.
     *
     * @param customerName raw customer name input
     * @return trimmed valid customer name
     * @throws IllegalArgumentException if the name is null or blank
     */
    public static String validateCustomerName(String customerName) {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty. Please enter your name.");
        }
        return customerName.trim();
    }

    /**
     * Validates and parses the rental duration text into a positive integer.
     *
     * @param durationText raw text from the duration input field
     * @return positive integer number of days
     * @throws IllegalArgumentException if the text is empty, non-numeric, zero, or negative
     */
    public static int validateAndParseDuration(String durationText) {
        if (durationText == null || durationText.trim().isEmpty()) {
            throw new IllegalArgumentException("Rental duration cannot be empty. Please enter the number of days.");
        }

        String trimmed = durationText.trim();
        int days;
        try {
            days = Integer.parseInt(trimmed);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "Invalid rental duration. Please enter a positive whole number (e.g., 3).");
        }

        if (days <= 0) {
            throw new IllegalArgumentException(
                    "Rental duration must be greater than 0. Negative numbers and zero are not allowed.");
        }

        return days;
    }

    /**
     * Calculates the total rental amount: Daily Rental Price x Number of Days.
     *
     * @param vehicle      selected vehicle
     * @param durationDays number of rental days
     * @return total rental cost in INR
     */
    public static long calculateTotalAmount(Vehicle vehicle, int durationDays) {
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle cannot be null.");
        }
        if (durationDays <= 0) {
            throw new IllegalArgumentException("Duration must be greater than zero.");
        }
        return (long) vehicle.getDailyPrice() * durationDays;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public int getDurationDays() {
        return durationDays;
    }

    public long getTotalAmount() {
        return totalAmount;
    }

    public String getFormattedTotalAmount() {
        return Vehicle.formatCurrency(totalAmount);
    }

    public Status getStatus() {
        return status;
    }

    /**
     * Marks this booking as confirmed.
     */
    public void confirm() {
        this.status = Status.CONFIRMED;
    }

    /**
     * Marks this booking as cancelled.
     */
    public void cancel() {
        this.status = Status.CANCELLED;
    }

    /**
     * Builds a clean, human-readable booking summary for dialogs and logs.
     *
     * @return formatted booking summary
     */
    public String getBookingSummary() {
        String dayWord = (durationDays == 1) ? "day" : "days";
        return String.format(
                "Customer Name: %s%n"
                        + "Vehicle: %s%n"
                        + "Daily Rate: %s / day%n"
                        + "Rental Duration: %d %s%n"
                        + "Total Amount: %s",
                customerName,
                vehicle.getName(),
                vehicle.getFormattedDailyPrice(),
                durationDays,
                dayWord,
                getFormattedTotalAmount()
        );
    }
}
