# Vehicle Rental System (Java Swing)

A desktop **Vehicle Rental System** built with **Java** and **Java Swing**. Users can select a vehicle, view its daily rental rate automatically, enter the rental duration in days, calculate the total rental cost with full input validation, review the booking summary, confirm or cancel a booking, reset the form, and exit safely.

---

## Features

- **Modern Dashboard UI**: Clean dark blue, white, and light blue two-column layout built purely with standard Java Swing (`JFrame`, `JPanel`, `JLabel`, `JTextField`, `JComboBox`, `JButton`, `JOptionPane`).
- **Live Daily Price Display**: Selecting a vehicle immediately displays its fixed daily rental price.
- **Automatic Calculation**: Computes `Total Rental Amount = Daily Rental Price × Number of Days` and displays complete booking details.
- **Confirm or Cancel Booking**: Prompts the user with a summary dialog to confirm or cancel the calculated booking and displays a `JOptionPane` confirmation message containing customer name, vehicle, duration, and total amount.
- **Input Validation**:
  - Rejects empty customer names.
  - Requires a vehicle selection.
  - Rejects empty, non-numeric, zero, or negative rental durations.
- **Reset & Safe Exit**: Clears all fields and booking details or safely exits after confirmation.

---

## Vehicle Rates

| Vehicle | Daily Rental Price |
| :--- | :--- |
| **Car** | ₹2,000 / day |
| **Bike** | ₹500 / day |
| **SUV** | ₹3,500 / day |
| **Van** | ₹2,500 / day |

---

## Project Structure

```text
VehicleRentalSystem/
├── src/
│   └── vehiclerental/
│       ├── Main.java              # Application entry point (public static void main)
│       ├── Vehicle.java           # Vehicle model, fixed rates, and currency formatting
│       ├── Rental.java            # Validation, rental calculation, and booking status
│       └── RentalSystemGUI.java   # Java Swing graphical user interface
├── test/
│   └── vehiclerental/
│       └── RentalSystemTest.java  # Automated test suite for all 10+ cases
├── screenshots/
│   ├── 01-initial-dashboard.png
│   ├── 02-calculated-car-3days.png
│   └── 03-confirmed-booking.png
└── README.md
```

---

## Entry Point File

Run **`src/vehiclerental/Main.java`** (`vehiclerental.Main`) to start the desktop application.

---

## How to Compile and Run (Command Line)

Make sure you have **JDK 8 or later** (tested on OpenJDK 21) installed.

### 1. Compile the application
From the `VehicleRentalSystem` project root directory:

```bash
javac -encoding UTF-8 -d out src/vehiclerental/*.java
```

### 2. Run the application
```bash
java -cp out vehiclerental.Main
```

*(Note on Windows: If your default `java` on `PATH` points to an older/broken Oracle shim, use your JDK's `java.exe`, e.g. `"C:\Program Files\Microsoft\jdk-21.0.13.102-hotspot\bin\java.exe" -cp out vehiclerental.Main`.)*

---

## How to Run in an IDE

- **IntelliJ IDEA**: Open the `VehicleRentalSystem` folder, mark `src` as **Sources Root** (if not already marked), open `src/vehiclerental/Main.java`, and click **Run 'Main.main()'**.
- **Eclipse**: Create a Java Project from existing location (`VehicleRentalSystem`) with `src` as the source folder, right-click `Main.java`, and select **Run As -> Java Application**.
- **NetBeans**: Create a **Java Application with Existing Sources**, select `src` as the Source Package Folder, set `vehiclerental.Main` as the Main Class, and click **Run Project**.

---

## Running the Automated Tests

Compile and run `test/vehiclerental/RentalSystemTest.java`:

```bash
javac -encoding UTF-8 -d out src/vehiclerental/*.java
javac -encoding UTF-8 -cp out -d out_test test/vehiclerental/RentalSystemTest.java
java -cp "out;out_test" vehiclerental.RentalSystemTest
```

On macOS/Linux, replace `;` with `:` in the classpath (`-cp "out:out_test"`).

### Verified Test Cases
1. Car for 3 days = ₹6,000
2. Bike for 2 days = ₹1,000
3. SUV for 2 days = ₹7,000
4. Van for 4 days = ₹10,000
5. Empty customer name shows validation error
6. Empty duration shows validation error
7. Negative duration shows validation error
8. Zero duration shows validation error
9. Invalid non-numeric text in duration shows validation error
10. Reset button clears all input fields and booking details
11. Confirm and Cancel booking workflows update status and show `JOptionPane` dialogs

---

## Screenshots

### Initial Dashboard
![Initial Dashboard](screenshots/01-initial-dashboard.png)

### Calculated Rental (Car for 3 Days = ₹6,000)
![Calculated Rental](screenshots/02-calculated-car-3days.png)

### Confirmed Booking State
![Confirmed Booking](screenshots/03-confirmed-booking.png)
