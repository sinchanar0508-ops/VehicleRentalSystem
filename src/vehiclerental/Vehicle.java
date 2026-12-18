package vehiclerental;

import java.text.NumberFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Represents a rentable vehicle with its type name and fixed daily rental price.
 */
public class Vehicle {

    private static final Locale INDIA_LOCALE = Locale.forLanguageTag("en-IN");

    private final String name;
    private final int dailyPrice;

    /**
     * Creates a new Vehicle instance.
     *
     * @param name       the display name / type of the vehicle (e.g., "Car")
     * @param dailyPrice the daily rental price in Indian Rupees (must be positive)
     */
    public Vehicle(String name, int dailyPrice) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle name cannot be empty.");
        }
        if (dailyPrice <= 0) {
            throw new IllegalArgumentException("Daily price must be greater than zero.");
        }
        this.name = name.trim();
        this.dailyPrice = dailyPrice;
    }

    /**
     * Returns the vehicle name.
     *
     * @return the vehicle name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the fixed daily rental price in INR.
     *
     * @return daily rental price
     */
    public int getDailyPrice() {
        return dailyPrice;
    }

    /**
     * Returns the daily rental price formatted with the Rupee symbol and commas.
     *
     * @return formatted price string (e.g., "₹2,000")
     */
    public String getFormattedDailyPrice() {
        return formatCurrency(dailyPrice);
    }

    /**
     * Formats an amount in Indian Rupees using en-IN grouping (e.g., ₹2,000).
     *
     * @param amount the numeric amount
     * @return formatted currency string
     */
    public static String formatCurrency(long amount) {
        NumberFormat formatter = NumberFormat.getNumberInstance(INDIA_LOCALE);
        return "₹" + formatter.format(amount);
    }

    /**
     * Returns the immutable list of available vehicles and their fixed daily rates.
     *
     * @return list of available vehicles
     */
    public static List<Vehicle> getDefaultVehicles() {
        return Collections.unmodifiableList(Arrays.asList(
                new Vehicle("Car", 2000),
                new Vehicle("Bike", 500),
                new Vehicle("SUV", 3500),
                new Vehicle("Van", 2500)
        ));
    }

    @Override
    public String toString() {
        return name;
    }
}
