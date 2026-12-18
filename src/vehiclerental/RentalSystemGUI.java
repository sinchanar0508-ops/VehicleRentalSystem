package vehiclerental;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;

/**
 * Main Swing GUI window for the Vehicle Rental System.
 * Provides inputs for customer name, vehicle selection, and rental duration,
 * live daily rate display, amount calculation, booking details summary,
 * confirmation/cancellation, reset, and safe exit.
 */
public final class RentalSystemGUI extends JFrame {

    private static final long serialVersionUID = 1L;

    /**
     * Abstraction over modal dialog calls, defaulting to Swing JOptionPane.
     */
    interface DialogHandler {
        void showMessage(Component parent, String message, String title, int messageType);
        int showConfirm(Component parent, String message, String title);
    }

    // Color palette: Dark Blue, White, and Light Blue
    private static final Color DARK_BLUE = new Color(15, 41, 74);
    private static final Color PRIMARY_BLUE = new Color(29, 91, 155);
    private static final Color PRIMARY_BLUE_HOVER = new Color(22, 73, 126);
    private static final Color DARK_BLUE_HOVER = new Color(10, 30, 56);
    private static final Color LIGHT_BLUE_BG = new Color(234, 242, 251);
    private static final Color LIGHT_BLUE_TINT = new Color(218, 233, 250);
    private static final Color LIGHT_BLUE_HOVER = new Color(198, 220, 245);
    private static final Color BORDER_BLUE = new Color(184, 208, 235);
    private static final Color CARD_WHITE = Color.WHITE;
    private static final Color TEXT_DARK = new Color(24, 39, 58);
    private static final Color TEXT_MUTED = new Color(86, 108, 134);
    private static final Color STATUS_CONFIRMED_BG = new Color(214, 238, 226);
    private static final Color STATUS_CONFIRMED_FG = new Color(18, 102, 62);
    private static final Color STATUS_CANCELLED_BG = new Color(250, 226, 226);
    private static final Color STATUS_CANCELLED_FG = new Color(158, 38, 38);

    private static final String FONT_FAMILY = "Segoe UI";
    private static final String PLACEHOLDER_VEHICLE = "-- Select a Vehicle --";

    // Input components
    private JTextField customerNameField;
    private JComboBox<Object> vehicleComboBox;
    private JTextField durationField;
    private JLabel dailyPriceValueLabel;

    // Booking details components
    private JLabel statusBadgeLabel;
    private JLabel detailCustomerLabel;
    private JLabel detailVehicleLabel;
    private JLabel detailDailyPriceLabel;
    private JLabel detailDurationLabel;
    private JLabel detailTotalAmountLabel;

    // Action buttons
    private JButton calculateButton;
    private JButton confirmButton;
    private JButton resetButton;
    private JButton exitButton;

    // Active calculated rental
    private transient Rental currentRental;
    private transient DialogHandler dialogHandler = new DialogHandler() {
        @Override
        public void showMessage(Component parent, String message, String title, int messageType) {
            JOptionPane.showMessageDialog(parent, message, title, messageType);
        }

        @Override
        public int showConfirm(Component parent, String message, String title) {
            return JOptionPane.showConfirmDialog(
                    parent,
                    message,
                    title,
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);
        }
    };

    /**
     * Constructs and initializes the Vehicle Rental System GUI.
     */
    public RentalSystemGUI() {
        super("VEHICLE RENTAL SYSTEM");
        initializeFrame();
        buildLayout();
        attachListeners();
        resetForm();
    }

    private void initializeFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(940, 660);
        setMinimumSize(new Dimension(860, 640));
        setLocationRelativeTo(null);
        setResizable(true);
    }

    private void buildLayout() {
        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(LIGHT_BLUE_BG);

        rootPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        rootPanel.add(createMainContentPanel(), BorderLayout.CENTER);
        rootPanel.add(createFooterPanel(), BorderLayout.SOUTH);

        setContentPane(rootPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(DARK_BLUE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 4));
        titleStack.setOpaque(false);

        JLabel titleLabel = new JLabel("VEHICLE RENTAL SYSTEM");
        titleLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Select a vehicle, enter rental days, and confirm your booking");
        subtitleLabel.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(188, 214, 242));
        subtitleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

        titleStack.add(titleLabel);
        titleStack.add(subtitleLabel);

        JLabel badgeLabel = new JLabel("INSTANT QUOTE & BOOKING");
        badgeLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
        badgeLabel.setForeground(DARK_BLUE);
        badgeLabel.setBackground(LIGHT_BLUE_TINT);
        badgeLabel.setOpaque(true);
        badgeLabel.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        JPanel rightBadgeWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        rightBadgeWrapper.setOpaque(false);
        rightBadgeWrapper.add(badgeLabel);

        headerPanel.add(titleStack, BorderLayout.WEST);
        headerPanel.add(rightBadgeWrapper, BorderLayout.EAST);
        return headerPanel;
    }

    private JPanel createMainContentPanel() {
        JPanel contentWrapper = new JPanel(new BorderLayout(0, 16));
        contentWrapper.setBackground(LIGHT_BLUE_BG);
        contentWrapper.setBorder(BorderFactory.createEmptyBorder(22, 26, 16, 26));

        JPanel columnsPanel = new JPanel(new GridLayout(1, 2, 22, 0));
        columnsPanel.setOpaque(false);
        columnsPanel.add(createRentalFormCard());
        columnsPanel.add(createBookingDetailsCard());

        contentWrapper.add(columnsPanel, BorderLayout.CENTER);
        contentWrapper.add(createActionBarPanel(), BorderLayout.SOUTH);
        return contentWrapper;
    }

    private JPanel createCardPanel(String headingText, String helperText) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_WHITE);
        Border lineBorder = BorderFactory.createLineBorder(BORDER_BLUE, 1);
        Border padding = BorderFactory.createEmptyBorder(20, 22, 20, 22);
        card.setBorder(BorderFactory.createCompoundBorder(lineBorder, padding));

        JPanel cardHeader = new JPanel(new GridLayout(2, 1, 0, 2));
        cardHeader.setOpaque(false);
        cardHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, LIGHT_BLUE_TINT),
                BorderFactory.createEmptyBorder(0, 0, 12, 0)
        ));

        JLabel headingLabel = new JLabel(headingText);
        headingLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 16));
        headingLabel.setForeground(DARK_BLUE);

        JLabel subLabel = new JLabel(helperText);
        subLabel.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        subLabel.setForeground(TEXT_MUTED);
        subLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

        cardHeader.add(headingLabel);
        cardHeader.add(subLabel);

        card.add(cardHeader, BorderLayout.NORTH);
        return card;
    }

    private JPanel createRentalFormCard() {
        JPanel card = createCardPanel(
                "Rental Information",
                "Fill in customer and rental details below"
        );

        JPanel formBody = new JPanel(new GridBagLayout());
        formBody.setOpaque(false);
        formBody.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        // 1. Customer Name
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 5, 0);
        formBody.add(createFieldLabel("Customer Name *"), gbc);

        customerNameField = createStyledTextField();
        customerNameField.setToolTipText("Enter the full name of the customer");
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 14, 0);
        formBody.add(customerNameField, gbc);

        // 2. Vehicle Selection
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 5, 0);
        formBody.add(createFieldLabel("Select Vehicle *"), gbc);

        vehicleComboBox = new JComboBox<>();
        vehicleComboBox.addItem(PLACEHOLDER_VEHICLE);
        for (Vehicle vehicle : Vehicle.getDefaultVehicles()) {
            vehicleComboBox.addItem(vehicle);
        }
        vehicleComboBox.setFont(new Font(FONT_FAMILY, Font.PLAIN, 14));
        vehicleComboBox.setBackground(Color.WHITE);
        vehicleComboBox.setForeground(TEXT_DARK);
        vehicleComboBox.setPreferredSize(new Dimension(240, 38));
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 14, 0);
        formBody.add(vehicleComboBox, gbc);

        // 3. Daily Rental Price Display
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 5, 0);
        formBody.add(createFieldLabel("Daily Rental Price"), gbc);

        JPanel priceDisplayBox = new JPanel(new BorderLayout());
        priceDisplayBox.setBackground(LIGHT_BLUE_BG);
        priceDisplayBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_BLUE, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        dailyPriceValueLabel = new JLabel("--");
        dailyPriceValueLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 15));
        dailyPriceValueLabel.setForeground(PRIMARY_BLUE);
        priceDisplayBox.add(dailyPriceValueLabel, BorderLayout.WEST);

        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 14, 0);
        formBody.add(priceDisplayBox, gbc);

        // 4. Rental Duration
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 5, 0);
        formBody.add(createFieldLabel("Rental Duration (Days) *"), gbc);

        durationField = createStyledTextField();
        durationField.setToolTipText("Enter a positive whole number of days (e.g., 3)");
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 10, 0);
        formBody.add(durationField, gbc);

        // Push fields neatly to top
        gbc.gridy = 8;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        formBody.add(Box.createVerticalGlue(), gbc);

        card.add(formBody, BorderLayout.CENTER);
        return card;
    }

    private JPanel createBookingDetailsCard() {
        JPanel card = createCardPanel(
                "Booking Details",
                "Review calculated rental charges before confirming"
        );

        JPanel detailsBody = new JPanel(new BorderLayout(0, 14));
        detailsBody.setOpaque(false);
        detailsBody.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));

        // Status row
        JPanel statusRow = new JPanel(new BorderLayout());
        statusRow.setOpaque(false);
        JLabel statusTitle = new JLabel("Booking Status");
        statusTitle.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        statusTitle.setForeground(TEXT_MUTED);

        statusBadgeLabel = new JLabel("Pending Input", SwingConstants.CENTER);
        statusBadgeLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
        statusBadgeLabel.setOpaque(true);
        statusBadgeLabel.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));

        statusRow.add(statusTitle, BorderLayout.WEST);
        statusRow.add(statusBadgeLabel, BorderLayout.EAST);

        // Key-value details grid
        JPanel rowsPanel = new JPanel(new GridLayout(4, 2, 10, 12));
        rowsPanel.setOpaque(false);
        rowsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 1, 0, LIGHT_BLUE_TINT),
                BorderFactory.createEmptyBorder(14, 2, 14, 2)
        ));

        detailCustomerLabel = createDetailValueLabel();
        detailVehicleLabel = createDetailValueLabel();
        detailDailyPriceLabel = createDetailValueLabel();
        detailDurationLabel = createDetailValueLabel();

        rowsPanel.add(createDetailKeyLabel("Customer Name"));
        rowsPanel.add(detailCustomerLabel);
        rowsPanel.add(createDetailKeyLabel("Selected Vehicle"));
        rowsPanel.add(detailVehicleLabel);
        rowsPanel.add(createDetailKeyLabel("Daily Rental Price"));
        rowsPanel.add(detailDailyPriceLabel);
        rowsPanel.add(createDetailKeyLabel("Rental Duration"));
        rowsPanel.add(detailDurationLabel);

        // Total amount highlight box
        JPanel totalPanel = new JPanel(new BorderLayout());
        totalPanel.setBackground(LIGHT_BLUE_TINT);
        totalPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_BLUE, 1),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JLabel totalCaption = new JLabel("Total Rental Amount");
        totalCaption.setFont(new Font(FONT_FAMILY, Font.BOLD, 14));
        totalCaption.setForeground(DARK_BLUE);

        detailTotalAmountLabel = new JLabel("--", SwingConstants.RIGHT);
        detailTotalAmountLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 22));
        detailTotalAmountLabel.setForeground(DARK_BLUE);

        totalPanel.add(totalCaption, BorderLayout.WEST);
        totalPanel.add(detailTotalAmountLabel, BorderLayout.EAST);

        JPanel centerContainer = new JPanel(new BorderLayout(0, 14));
        centerContainer.setOpaque(false);
        centerContainer.add(statusRow, BorderLayout.NORTH);
        centerContainer.add(rowsPanel, BorderLayout.CENTER);

        detailsBody.add(centerContainer, BorderLayout.NORTH);
        detailsBody.add(totalPanel, BorderLayout.SOUTH);

        card.add(detailsBody, BorderLayout.CENTER);
        return card;
    }

    private JPanel createActionBarPanel() {
        JPanel actionPanel = new JPanel(new GridLayout(1, 4, 14, 0));
        actionPanel.setOpaque(false);

        calculateButton = createStyledButton(
                "Calculate Amount",
                PRIMARY_BLUE,
                PRIMARY_BLUE_HOVER,
                Color.WHITE,
                PRIMARY_BLUE
        );
        confirmButton = createStyledButton(
                "Confirm Booking",
                DARK_BLUE,
                DARK_BLUE_HOVER,
                Color.WHITE,
                DARK_BLUE
        );
        resetButton = createStyledButton(
                "Reset",
                LIGHT_BLUE_TINT,
                LIGHT_BLUE_HOVER,
                DARK_BLUE,
                BORDER_BLUE
        );
        exitButton = createStyledButton(
                "Exit",
                Color.WHITE,
                new Color(235, 240, 246),
                DARK_BLUE,
                BORDER_BLUE
        );

        actionPanel.add(calculateButton);
        actionPanel.add(confirmButton);
        actionPanel.add(resetButton);
        actionPanel.add(exitButton);
        return actionPanel;
    }

    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(DARK_BLUE);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(9, 26, 9, 26));

        JLabel ratesLabel = new JLabel(
                "Daily Rates:   Car: ₹2,000/day   |   Bike: ₹500/day   |   SUV: ₹3,500/day   |   Van: ₹2,500/day");
        ratesLabel.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        ratesLabel.setForeground(new Color(205, 224, 245));
        ratesLabel.setHorizontalAlignment(SwingConstants.CENTER);

        footerPanel.add(ratesLabel, BorderLayout.CENTER);
        return footerPanel;
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        label.setForeground(DARK_BLUE);
        return label;
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font(FONT_FAMILY, Font.PLAIN, 14));
        field.setForeground(TEXT_DARK);
        field.setBackground(Color.WHITE);
        field.setPreferredSize(new Dimension(240, 38));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_BLUE, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return field;
    }

    private JLabel createDetailKeyLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
        label.setForeground(TEXT_MUTED);
        return label;
    }

    private JLabel createDetailValueLabel() {
        JLabel label = new JLabel("--", SwingConstants.RIGHT);
        label.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        label.setForeground(TEXT_DARK);
        return label;
    }

    private JButton createStyledButton(
            String text,
            final Color bgColor,
            final Color hoverColor,
            Color fgColor,
            Color borderColor) {
        final JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(160, 44));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        return button;
    }

    private void attachListeners() {
        vehicleComboBox.addActionListener(e -> onVehicleSelected());
        calculateButton.addActionListener(e -> handleCalculateAmount());
        confirmButton.addActionListener(e -> handleConfirmBooking());
        resetButton.addActionListener(e -> resetForm());
        exitButton.addActionListener(e -> handleExit());
        durationField.addActionListener(e -> handleCalculateAmount());

        DocumentListener invalidateQuoteListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                invalidateCalculatedRental();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                invalidateCalculatedRental();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                invalidateCalculatedRental();
            }
        };

        customerNameField.getDocument().addDocumentListener(invalidateQuoteListener);
        durationField.getDocument().addDocumentListener(invalidateQuoteListener);
    }

    private void onVehicleSelected() {
        Vehicle selected = getSelectedVehicle();
        if (selected != null) {
            dailyPriceValueLabel.setText(selected.getFormattedDailyPrice() + " / day");
        } else {
            dailyPriceValueLabel.setText("--");
        }
        invalidateCalculatedRental();
    }

    private void invalidateCalculatedRental() {
        if (currentRental != null) {
            currentRental = null;
            clearBookingDetailsDisplay("Pending Recalculation");
        }
    }

    /**
     * Validates all form inputs, calculates the total rental amount,
     * and updates the Booking Details card.
     *
     * @return true if inputs were valid and calculation succeeded; false otherwise
     */
    public boolean handleCalculateAmount() {
        String customerName;
        try {
            customerName = Rental.validateCustomerName(customerNameField.getText());
        } catch (IllegalArgumentException ex) {
            showErrorDialog(ex.getMessage(), "Invalid Customer Name");
            customerNameField.requestFocusInWindow();
            return false;
        }

        Vehicle selectedVehicle = getSelectedVehicle();
        if (selectedVehicle == null) {
            showErrorDialog("Please select a vehicle from the dropdown list.", "Vehicle Not Selected");
            vehicleComboBox.requestFocusInWindow();
            return false;
        }

        int durationDays;
        try {
            durationDays = Rental.validateAndParseDuration(durationField.getText());
        } catch (IllegalArgumentException ex) {
            showErrorDialog(ex.getMessage(), "Invalid Rental Duration");
            durationField.requestFocusInWindow();
            return false;
        }

        currentRental = new Rental(customerName, selectedVehicle, durationDays);
        updateBookingDetailsDisplay(currentRental);
        return true;
    }

    /**
     * Handles booking confirmation or cancellation after calculation.
     */
    public void handleConfirmBooking() {
        if (currentRental == null) {
            showWarningDialog(
                    "Please calculate the rental amount before confirming the booking.",
                    "Calculation Required");
            return;
        }

        if (currentRental.getStatus() == Rental.Status.CONFIRMED) {
            showInfoDialog(
                    "This booking has already been confirmed.\n\n" + currentRental.getBookingSummary(),
                    "Already Confirmed");
            return;
        }

        int choice = showConfirmDialog(
                "Please review your booking details:\n\n"
                        + currentRental.getBookingSummary()
                        + "\n\nClick YES to confirm or NO to cancel this booking.",
                "Confirm Booking");

        if (choice == JOptionPane.YES_OPTION) {
            currentRental.confirm();
            updateBookingDetailsDisplay(currentRental);
            showInfoDialog(
                    "Booking Confirmed Successfully!\n\n" + currentRental.getBookingSummary(),
                    "Booking Confirmed");
        } else if (choice == JOptionPane.NO_OPTION) {
            currentRental.cancel();
            updateBookingDetailsDisplay(currentRental);
            showInfoDialog(
                    "Booking has been cancelled. You may modify the details or reset the form.",
                    "Booking Cancelled");
        }
    }

    /**
     * Resets all input fields, selections, and booking summary details.
     */
    public void resetForm() {
        currentRental = null;
        customerNameField.setText("");
        durationField.setText("");
        vehicleComboBox.setSelectedIndex(0);
        dailyPriceValueLabel.setText("--");
        clearBookingDetailsDisplay("Pending Input");
        customerNameField.requestFocusInWindow();
    }

    private void handleExit() {
        int choice = showConfirmDialog(
                "Are you sure you want to exit the Vehicle Rental System?",
                "Confirm Exit");
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }

    private Vehicle getSelectedVehicle() {
        Object selected = vehicleComboBox.getSelectedItem();
        if (selected instanceof Vehicle) {
            return (Vehicle) selected;
        }
        return null;
    }

    private void updateBookingDetailsDisplay(Rental rental) {
        String dayWord = (rental.getDurationDays() == 1) ? "day" : "days";
        detailCustomerLabel.setText(rental.getCustomerName());
        detailVehicleLabel.setText(rental.getVehicle().getName());
        detailDailyPriceLabel.setText(rental.getVehicle().getFormattedDailyPrice() + " / day");
        detailDurationLabel.setText(rental.getDurationDays() + " " + dayWord);
        detailTotalAmountLabel.setText(rental.getFormattedTotalAmount());

        applyStatusBadgeStyle(rental.getStatus());
    }

    private void clearBookingDetailsDisplay(String statusText) {
        detailCustomerLabel.setText("--");
        detailVehicleLabel.setText("--");
        detailDailyPriceLabel.setText("--");
        detailDurationLabel.setText("--");
        detailTotalAmountLabel.setText("--");

        statusBadgeLabel.setText(statusText);
        statusBadgeLabel.setBackground(LIGHT_BLUE_TINT);
        statusBadgeLabel.setForeground(DARK_BLUE);
    }

    private void applyStatusBadgeStyle(Rental.Status status) {
        statusBadgeLabel.setText(status.getDisplayText());
        switch (status) {
            case CONFIRMED:
                statusBadgeLabel.setBackground(STATUS_CONFIRMED_BG);
                statusBadgeLabel.setForeground(STATUS_CONFIRMED_FG);
                break;
            case CANCELLED:
                statusBadgeLabel.setBackground(STATUS_CANCELLED_BG);
                statusBadgeLabel.setForeground(STATUS_CANCELLED_FG);
                break;
            case CALCULATED:
            default:
                statusBadgeLabel.setBackground(LIGHT_BLUE_TINT);
                statusBadgeLabel.setForeground(PRIMARY_BLUE);
                break;
        }
    }

    // Dialog helpers

    private void showErrorDialog(String message, String title) {
        dialogHandler.showMessage(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    private void showWarningDialog(String message, String title) {
        dialogHandler.showMessage(this, message, title, JOptionPane.WARNING_MESSAGE);
    }

    private void showInfoDialog(String message, String title) {
        dialogHandler.showMessage(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private int showConfirmDialog(String message, String title) {
        return dialogHandler.showConfirm(this, message, title);
    }

    void setDialogHandler(DialogHandler dialogHandler) {
        if (dialogHandler != null) {
            this.dialogHandler = dialogHandler;
        }
    }

    // Package-private / public accessors for verification and testing

    public JTextField getCustomerNameField() {
        return customerNameField;
    }

    public JComboBox<Object> getVehicleComboBox() {
        return vehicleComboBox;
    }

    public JTextField getDurationField() {
        return durationField;
    }

    public JLabel getDailyPriceValueLabel() {
        return dailyPriceValueLabel;
    }

    public JLabel getStatusBadgeLabel() {
        return statusBadgeLabel;
    }

    public JLabel getDetailCustomerLabel() {
        return detailCustomerLabel;
    }

    public JLabel getDetailVehicleLabel() {
        return detailVehicleLabel;
    }

    public JLabel getDetailDailyPriceLabel() {
        return detailDailyPriceLabel;
    }

    public JLabel getDetailDurationLabel() {
        return detailDurationLabel;
    }

    public JLabel getDetailTotalAmountLabel() {
        return detailTotalAmountLabel;
    }

    public JButton getCalculateButton() {
        return calculateButton;
    }

    public JButton getConfirmButton() {
        return confirmButton;
    }

    public JButton getResetButton() {
        return resetButton;
    }

    public JButton getExitButton() {
        return exitButton;
    }

    public Rental getCurrentRental() {
        return currentRental;
    }

    /**
     * Ensures layout is validated and visible at its preferred dimensions (useful for rendering checks).
     */
    public Component getRootContent() {
        return getContentPane();
    }
}
