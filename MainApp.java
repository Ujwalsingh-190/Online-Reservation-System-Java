package com.reservation;

import com.formdev.flatlaf.FlatDarkLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * MainApp is the main entry point and GUI container of the Online Reservation System.
 * It coordinates the Login panel, the main Dashboard, Booking Form, Cancellation Form, 
 * and the booking records table.
 */
public class MainApp extends JFrame {

    private final CardLayout cardLayout;
    private final JPanel mainContainer;
    
    // UI Components for Booking Form
    private JTextField txtPassengerName;
    private JTextField txtTrainNumber;
    private JTextField txtTrainName;
    private JComboBox<String> comboClassType;
    private JTextField txtJourneyDate;
    private JTextField txtFrom;
    private JTextField txtTo;
    
    // UI Components for Cancellation Form
    private JTextField txtCancelPnr;
    private JButton btnSearchCancel;
    private JButton btnConfirmCancel;
    
    // Cancellation Details Labels
    private JLabel lblDetailPnr;
    private JLabel lblDetailName;
    private JLabel lblDetailTrain;
    private JLabel lblDetailClass;
    private JLabel lblDetailDate;
    private JLabel lblDetailRoute;
    private JLabel lblDetailStatus;
    private JPanel panelDetailsCard; // Container for displaying ticket details
    
    // View Bookings Table Components
    private JTable bookingsTable;
    private DefaultTableModel tableModel;

    // A map matching popular train numbers to their official train names
    private final Map<String, String> trainDatabase;
    private DatabaseHelper.Ticket activeCancelTicket = null; // Store the currently searched ticket for cancellation

    public MainApp() {
        // Initialize the train mapping
        trainDatabase = new HashMap<>();
        trainDatabase.put("12301", "Rajdhani Express (NDLS-HWH)");
        trainDatabase.put("12002", "Shatabdi Express (NDLS-BPL)");
        trainDatabase.put("22436", "Vande Bharat Express (NDLS-BSB)");
        trainDatabase.put("12951", "Mumbai Rajdhani Express");
        trainDatabase.put("12626", "Kerala Express (NDLS-TVC)");
        trainDatabase.put("12260", "Duronto Express (SDAH-HWH)");

        // Set up basic frame properties
        setTitle("Online Reservation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 600);
        setLocationRelativeTo(null); // Center the window on screen

        // We use CardLayout to switch between the Login Screen and the Main Dashboard
        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);

        // Build and add the Login Panel
        JPanel loginPanel = createLoginPanel();
        mainContainer.add(loginPanel, "LoginCard");

        // Build and add the Dashboard Panel
        JPanel dashboardPanel = createDashboardPanel();
        mainContainer.add(dashboardPanel, "DashboardCard");

        // Set the container as the frame's content pane
        add(mainContainer);

        // Show the login card first
        cardLayout.show(mainContainer, "LoginCard");
    }

    /**
     * Creates the elegant Login Panel.
     */
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(30, 31, 34)); // Sleek dark charcoal background

        // Create a rounded container (Card) for the login form
        JPanel loginCard = new JPanel();
        loginCard.setLayout(new BoxLayout(loginCard, BoxLayout.Y_AXIS));
        loginCard.setBackground(new Color(43, 45, 48)); // Slightly lighter card background
        loginCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 63, 65), 1),
                new EmptyBorder(30, 40, 30, 40)
        ));

        // Application Title
        JLabel lblTitle = new JLabel("ONLINE RESERVATION SYSTEM");
        lblTitle.setFont(new Font("Outfit", Font.BOLD, 22));
        lblTitle.setForeground(new Color(99, 102, 241)); // Indigo Accent color
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Subtitle
        JLabel lblSub = new JLabel("Secure Authorized Access Portal");
        lblSub.setFont(new Font("Outfit", Font.PLAIN, 12));
        lblSub.setForeground(new Color(150, 150, 150));
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblSub.setBorder(new EmptyBorder(5, 0, 25, 0));

        // Username Field Label
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Outfit", Font.BOLD, 12));
        lblUser.setForeground(new Color(200, 200, 200));
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Username Field
        JTextField txtUsername = new JTextField(15);
        txtUsername.setMaximumSize(new Dimension(300, 35));
        txtUsername.setFont(new Font("Outfit", Font.PLAIN, 14));
        txtUsername.putClientProperty("JComponent.roundRect", true); // Native FlatLaf rounding
        txtUsername.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Password Field Label
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Outfit", Font.BOLD, 12));
        lblPass.setForeground(new Color(200, 200, 200));
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblPass.setBorder(new EmptyBorder(10, 0, 0, 0));

        // Password Field
        JPasswordField txtPassword = new JPasswordField(15);
        txtPassword.setMaximumSize(new Dimension(300, 35));
        txtPassword.setFont(new Font("Outfit", Font.PLAIN, 14));
        txtPassword.putClientProperty("JComponent.roundRect", true); // Native FlatLaf rounding
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Login Button
        JButton btnLogin = new JButton("Login");
        btnLogin.setMaximumSize(new Dimension(300, 38));
        btnLogin.setFont(new Font("Outfit", Font.BOLD, 14));
        btnLogin.setBackground(new Color(99, 102, 241)); // Indigo background
        btnLogin.setForeground(Color.WHITE);
        btnLogin.putClientProperty("JButton.buttonType", "roundRect"); // Native FlatLaf rounded button
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Spacers and building the login card
        loginCard.add(lblTitle);
        loginCard.add(lblSub);
        
        JPanel formContainer = new JPanel();
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));
        formContainer.setBackground(new Color(43, 45, 48));
        formContainer.add(lblUser);
        formContainer.add(Box.createRigidArea(new Dimension(0, 5)));
        formContainer.add(txtUsername);
        formContainer.add(Box.createRigidArea(new Dimension(0, 10)));
        formContainer.add(lblPass);
        formContainer.add(Box.createRigidArea(new Dimension(0, 5)));
        formContainer.add(txtPassword);
        formContainer.add(Box.createRigidArea(new Dimension(0, 20)));
        formContainer.add(btnLogin);
        
        loginCard.add(formContainer);

        // Add action listener to validate username/password via database
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = txtUsername.getText().trim();
                String password = new String(txtPassword.getPassword());

                if (username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(MainApp.this, 
                            "Please enter both username and password.", 
                            "Input Required", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // Query database
                boolean isValid = DatabaseHelper.validateLogin(username, password);
                if (isValid) {
                    // Transition to Dashboard
                    cardLayout.show(mainContainer, "DashboardCard");
                    refreshBookingsTable(); // Load bookings table data
                    JOptionPane.showMessageDialog(MainApp.this, 
                            "Welcome back, " + username + "! Login Successful.", 
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(MainApp.this, 
                            "Invalid Login ID or Password. Try again.\n(Default: admin / admin123)", 
                            "Authentication Failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Add enter key trigger for ease of use
        ActionListener loginSubmit = e -> btnLogin.doClick();
        txtUsername.addActionListener(loginSubmit);
        txtPassword.addActionListener(loginSubmit);

        // Center card on panel
        panel.add(loginCard);
        return panel;
    }

    /**
     * Creates the main Tabbed Dashboard Panel.
     */
    private JPanel createDashboardPanel() {
        JPanel dashboard = new JPanel(new BorderLayout());
        dashboard.setBackground(new Color(30, 31, 34));

        // Header Panel (Topbar)
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(43, 45, 48));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(60, 63, 65)),
                new EmptyBorder(12, 20, 12, 20)
        ));

        JLabel lblTitle = new JLabel("RESERVATION DASHBOARD");
        lblTitle.setFont(new Font("Outfit", Font.BOLD, 18));
        lblTitle.setForeground(new Color(99, 102, 241));

        JButton btnLogout = new JButton("Logout");
        btnLogout.setFont(new Font("Outfit", Font.PLAIN, 12));
        btnLogout.putClientProperty("JButton.buttonType", "roundRect");
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(MainApp.this, 
                    "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                cardLayout.show(mainContainer, "LoginCard");
            }
        });

        header.add(lblTitle, BorderLayout.WEST);
        header.add(btnLogout, BorderLayout.EAST);
        dashboard.add(header, BorderLayout.NORTH);

        // Tabbed Pane Setup
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Outfit", Font.BOLD, 13));

        // Tab 1: Booking Form (Reservation System)
        tabbedPane.addTab("Book Ticket", createBookingPanel());

        // Tab 2: Cancellation Form (Cancellation System)
        tabbedPane.addTab("Cancel Ticket", createCancellationPanel());

        // Tab 3: Database Viewer (All Bookings)
        tabbedPane.addTab("All Bookings", createViewBookingsPanel());

        dashboard.add(tabbedPane, BorderLayout.CENTER);
        return dashboard;
    }

    /**
     * Tab 1: Create the Booking / Reservation Panel.
     */
    private JPanel createBookingPanel() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        // Create a central container for form inputs
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(new Color(43, 45, 48));
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 63, 65), 1),
                new EmptyBorder(25, 35, 25, 35)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new java.awt.Insets(8, 10, 8, 10);

        Font labelFont = new Font("Outfit", Font.BOLD, 13);
        Font fieldFont = new Font("Outfit", Font.PLAIN, 13);

        // --- ROW 0: Form Header ---
        JLabel formHeader = new JLabel("TICKET RESERVATION FORM");
        formHeader.setFont(new Font("Outfit", Font.BOLD, 16));
        formHeader.setForeground(new Color(99, 102, 241));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        formCard.add(formHeader, gbc);

        // Reset gridwidth for normal rows
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;

        // --- ROW 1: Passenger Name ---
        JLabel lblName = new JLabel("Passenger Name:");
        lblName.setFont(labelFont);
        gbc.gridx = 0;
        gbc.gridy = 1;
        formCard.add(lblName, gbc);

        txtPassengerName = new JTextField(20);
        txtPassengerName.setFont(fieldFont);
        txtPassengerName.putClientProperty("JComponent.roundRect", true);
        gbc.gridx = 1;
        formCard.add(txtPassengerName, gbc);

        // --- ROW 2: Train Number (Direct Text Input) ---
        JLabel lblTrainNo = new JLabel("Train Number:");
        lblTrainNo.setFont(labelFont);
        gbc.gridx = 0;
        gbc.gridy = 2;
        formCard.add(lblTrainNo, gbc);

        txtTrainNumber = new JTextField(20);
        txtTrainNumber.setFont(fieldFont);
        txtTrainNumber.putClientProperty("JComponent.roundRect", true);
        txtTrainNumber.putClientProperty("JTextField.placeholderText", "e.g., 12301 or custom"); // Native FlatLaf placeholder!
        gbc.gridx = 1;
        formCard.add(txtTrainNumber, gbc);

        // --- ROW 3: Train Name (Auto-populates!) ---
        JLabel lblTrainName = new JLabel("Train Name:");
        lblTrainName.setFont(labelFont);
        gbc.gridx = 0;
        gbc.gridy = 3;
        formCard.add(lblTrainName, gbc);

        txtTrainName = new JTextField(20);
        txtTrainName.setFont(fieldFont);
        txtTrainName.setEditable(false); // Read-only by default for auto-fill
        txtTrainName.setText("");
        txtTrainName.putClientProperty("JComponent.roundRect", true);
        gbc.gridx = 1;
        formCard.add(txtTrainName, gbc);

        // ACTION: Auto-populate Train Name when Train Number text changes!
        txtTrainNumber.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void updateTrainName() {
                // Ensure thread safety in document modification
                SwingUtilities.invokeLater(() -> {
                    String trainNo = txtTrainNumber.getText().trim();
                    if (trainDatabase.containsKey(trainNo)) {
                        txtTrainName.setText(trainDatabase.get(trainNo));
                        txtTrainName.setEditable(false); // Locked since it is pre-loaded
                    } else {
                        // Custom train number: clear preloaded data and allow user to type custom name
                        if (trainNo.isEmpty()) {
                            txtTrainName.setText("");
                            txtTrainName.setEditable(false);
                        } else {
                            txtTrainName.setEditable(true);
                            if (txtTrainName.getText().isEmpty() || trainDatabase.containsValue(txtTrainName.getText())) {
                                txtTrainName.setText("");
                            }
                        }
                    }
                });
            }

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updateTrainName(); }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updateTrainName(); }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateTrainName(); }
        });

        // --- ROW 4: Class Type (Dropdown) ---
        JLabel lblClass = new JLabel("Class Type:");
        lblClass.setFont(labelFont);
        gbc.gridx = 0;
        gbc.gridy = 4;
        formCard.add(lblClass, gbc);

        String[] classes = {"Sleeper Class (SL)", "AC 3 Tier (3A)", "AC 2 Tier (2A)", "AC 1st Class (1A)", "General (GEN)"};
        comboClassType = new JComboBox<>(classes);
        comboClassType.setFont(fieldFont);
        comboClassType.putClientProperty("JComponent.roundRect", true);
        gbc.gridx = 1;
        formCard.add(comboClassType, gbc);

        // --- ROW 5: Journey Date (Prepopulated with tomorrow's virtual date) ---
        JLabel lblDate = new JLabel("Date of Journey (DD-MM-YYYY):");
        lblDate.setFont(labelFont);
        gbc.gridx = 0;
        gbc.gridy = 5;
        formCard.add(lblDate, gbc);

        txtJourneyDate = new JTextField("02-06-2026", 20); // Default placeholder date
        txtJourneyDate.setFont(fieldFont);
        txtJourneyDate.putClientProperty("JComponent.roundRect", true);
        gbc.gridx = 1;
        formCard.add(txtJourneyDate, gbc);

        // --- ROW 6: From Location ---
        JLabel lblFrom = new JLabel("From (Place):");
        lblFrom.setFont(labelFont);
        gbc.gridx = 0;
        gbc.gridy = 6;
        formCard.add(lblFrom, gbc);

        txtFrom = new JTextField(20);
        txtFrom.setFont(fieldFont);
        txtFrom.putClientProperty("JComponent.roundRect", true);
        gbc.gridx = 1;
        formCard.add(txtFrom, gbc);

        // --- ROW 7: To Destination ---
        JLabel lblTo = new JLabel("To Destination:");
        lblTo.setFont(labelFont);
        gbc.gridx = 0;
        gbc.gridy = 7;
        formCard.add(lblTo, gbc);

        txtTo = new JTextField(20);
        txtTo.setFont(fieldFont);
        txtTo.putClientProperty("JComponent.roundRect", true);
        gbc.gridx = 1;
        formCard.add(txtTo, gbc);

        // --- ROW 8: "Insert" (Book) Button ---
        JButton btnBook = new JButton("Book Ticket (Insert)");
        btnBook.setFont(new Font("Outfit", Font.BOLD, 14));
        btnBook.setBackground(new Color(99, 102, 241));
        btnBook.setForeground(Color.WHITE);
        btnBook.putClientProperty("JButton.buttonType", "roundRect");
        btnBook.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 2;
        gbc.insets = new java.awt.Insets(15, 10, 5, 10);
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        formCard.add(btnBook, gbc);

        // Action listener for Book/Insert Ticket button
        btnBook.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = txtPassengerName.getText().trim();
                String trainNo = txtTrainNumber.getText().trim();
                String trainName = txtTrainName.getText().trim();
                String classType = comboClassType.getSelectedItem().toString();
                String date = txtJourneyDate.getText().trim();
                String fromLoc = txtFrom.getText().trim();
                String toLoc = txtTo.getText().trim();

                // Validation
                if (name.isEmpty() || trainNo.isEmpty() || trainName.isEmpty() || 
                        date.isEmpty() || fromLoc.isEmpty() || toLoc.isEmpty()) {
                    JOptionPane.showMessageDialog(MainApp.this, 
                            "Please fill all fields before inserting the booking.", 
                            "Missing Fields", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // Insert into SQLite database
                int generatedPnr = DatabaseHelper.createReservation(name, trainNo, trainName, classType, date, fromLoc, toLoc);
                if (generatedPnr != -1) {
                    // Success!
                    JOptionPane.showMessageDialog(MainApp.this, 
                            "Ticket Booked Successfully!\n\n" +
                            "Passenger: " + name + "\n" +
                            "Train: " + trainNo + " - " + trainName + "\n" +
                            "Route: " + fromLoc + " to " + toLoc + "\n" +
                            "Generated PNR Number: " + generatedPnr + "\n\n" +
                            "Please save this PNR number for reference or cancellation.", 
                            "Booking Successful", JOptionPane.INFORMATION_MESSAGE);
                    
                    // Reset fields
                    txtPassengerName.setText("");
                    txtTrainNumber.setText("");
                    txtTrainName.setText("");
                    txtTrainName.setEditable(false);
                    comboClassType.setSelectedIndex(0);
                    txtFrom.setText("");
                    txtTo.setText("");
                    
                    // Refresh database table
                    refreshBookingsTable();
                } else {
                    JOptionPane.showMessageDialog(MainApp.this, 
                            "Error: Failed to register the booking. Try again.", 
                            "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Add card to center panel
        mainPanel.add(formCard);
        return mainPanel;
    }

    /**
     * Tab 2: Create the Cancellation Panel.
     */
    private JPanel createCancellationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));

        // North Panel: Search Input
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        searchBar.setBackground(new Color(43, 45, 48));
        searchBar.setBorder(BorderFactory.createLineBorder(new Color(60, 63, 65), 1));

        JLabel lblSearchPnr = new JLabel("Enter PNR Number:");
        lblSearchPnr.setFont(new Font("Outfit", Font.BOLD, 14));

        txtCancelPnr = new JTextField(12);
        txtCancelPnr.setFont(new Font("Outfit", Font.PLAIN, 14));
        txtCancelPnr.putClientProperty("JComponent.roundRect", true);

        btnSearchCancel = new JButton("Search Ticket");
        btnSearchCancel.setFont(new Font("Outfit", Font.BOLD, 12));
        btnSearchCancel.setBackground(new Color(99, 102, 241));
        btnSearchCancel.setForeground(Color.WHITE);
        btnSearchCancel.putClientProperty("JButton.buttonType", "roundRect");
        btnSearchCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        searchBar.add(lblSearchPnr);
        searchBar.add(txtCancelPnr);
        searchBar.add(btnSearchCancel);
        panel.add(searchBar, BorderLayout.NORTH);

        // Center Panel: Displays Search Results
        panelDetailsCard = new JPanel(new BorderLayout());
        panelDetailsCard.setBackground(new Color(43, 45, 48));
        panelDetailsCard.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(60, 63, 65), 1),
                "Ticket Details", TitledBorder.LEFT, TitledBorder.TOP, 
                new Font("Outfit", Font.BOLD, 13), new Color(150, 150, 150)
        ));

        // Inner layout to hold details beautifully
        JPanel detailsGrid = new JPanel(new GridLayout(7, 2, 10, 10));
        detailsGrid.setBackground(new Color(43, 45, 48));
        detailsGrid.setBorder(new EmptyBorder(20, 40, 20, 40));

        Font detailTitleFont = new Font("Outfit", Font.BOLD, 13);
        Font detailValFont = new Font("Outfit", Font.PLAIN, 14);

        // 1. PNR
        JLabel lblTitlePnr = new JLabel("PNR Number:");
        lblTitlePnr.setFont(detailTitleFont);
        lblDetailPnr = new JLabel("---");
        lblDetailPnr.setFont(detailValFont);
        detailsGrid.add(lblTitlePnr);
        detailsGrid.add(lblDetailPnr);

        // 2. Passenger Name
        JLabel lblTitleName = new JLabel("Passenger Name:");
        lblTitleName.setFont(detailTitleFont);
        lblDetailName = new JLabel("---");
        lblDetailName.setFont(detailValFont);
        detailsGrid.add(lblTitleName);
        detailsGrid.add(lblDetailName);

        // 3. Train
        JLabel lblTitleTrain = new JLabel("Train Details:");
        lblTitleTrain.setFont(detailTitleFont);
        lblDetailTrain = new JLabel("---");
        lblDetailTrain.setFont(detailValFont);
        detailsGrid.add(lblTitleTrain);
        detailsGrid.add(lblDetailTrain);

        // 4. Class Type
        JLabel lblTitleClass = new JLabel("Class Type:");
        lblTitleClass.setFont(detailTitleFont);
        lblDetailClass = new JLabel("---");
        lblDetailClass.setFont(detailValFont);
        detailsGrid.add(lblTitleClass);
        detailsGrid.add(lblDetailClass);

        // 5. Journey Date
        JLabel lblTitleDate = new JLabel("Journey Date:");
        lblTitleDate.setFont(detailTitleFont);
        lblDetailDate = new JLabel("---");
        lblDetailDate.setFont(detailValFont);
        detailsGrid.add(lblTitleDate);
        detailsGrid.add(lblDetailDate);

        // 6. Route
        JLabel lblTitleRoute = new JLabel("Route (From - To):");
        lblTitleRoute.setFont(detailTitleFont);
        lblDetailRoute = new JLabel("---");
        lblDetailRoute.setFont(detailValFont);
        detailsGrid.add(lblTitleRoute);
        detailsGrid.add(lblDetailRoute);

        // 7. Status
        JLabel lblTitleStatus = new JLabel("Ticket Status:");
        lblTitleStatus.setFont(detailTitleFont);
        lblDetailStatus = new JLabel("---");
        lblDetailStatus.setFont(new Font("Outfit", Font.BOLD, 14));
        detailsGrid.add(lblTitleStatus);
        detailsGrid.add(lblDetailStatus);

        panelDetailsCard.add(detailsGrid, BorderLayout.CENTER);
        panel.add(panelDetailsCard, BorderLayout.CENTER);

        // South Panel: OK / Cancel Confirmation Button
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 15));
        actionPanel.setBackground(new Color(30, 31, 34));

        btnConfirmCancel = new JButton("Confirm Cancellation (OK)");
        btnConfirmCancel.setFont(new Font("Outfit", Font.BOLD, 14));
        btnConfirmCancel.setBackground(new Color(239, 68, 68)); // Red color for critical cancel action
        btnConfirmCancel.setForeground(Color.WHITE);
        btnConfirmCancel.putClientProperty("JButton.buttonType", "roundRect");
        btnConfirmCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnConfirmCancel.setEnabled(false); // Disabled until ticket is loaded

        actionPanel.add(btnConfirmCancel);
        panel.add(actionPanel, BorderLayout.SOUTH);

        // SEARCH ACTION LISTENER
        ActionListener searchAction = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String pnrInput = txtCancelPnr.getText().trim();
                if (pnrInput.isEmpty()) {
                    JOptionPane.showMessageDialog(MainApp.this, 
                            "Please enter a PNR number to search.", 
                            "Input Required", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int pnr;
                try {
                    pnr = Integer.parseInt(pnrInput);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(MainApp.this, 
                            "Invalid PNR format. PNR must be a 5-digit number.", 
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Query database
                DatabaseHelper.Ticket ticket = DatabaseHelper.getReservation(pnr);
                if (ticket != null) {
                    activeCancelTicket = ticket;
                    
                    // Display details
                    lblDetailPnr.setText(String.valueOf(ticket.getPnr()));
                    lblDetailName.setText(ticket.getPassengerName());
                    lblDetailTrain.setText(ticket.getTrainNumber() + " - " + ticket.getTrainName());
                    lblDetailClass.setText(ticket.getClassType());
                    lblDetailDate.setText(ticket.getJourneyDate());
                    lblDetailRoute.setText(ticket.getFromLocation() + "  ➡  " + ticket.getToLocation());
                    
                    // Style status label
                    if (ticket.getStatus().equals("BOOKED")) {
                        lblDetailStatus.setText("ACTIVE BOOKING");
                        lblDetailStatus.setForeground(new Color(34, 197, 94)); // Emerald green
                        btnConfirmCancel.setEnabled(true); // Enable OK button to cancel it
                    } else {
                        lblDetailStatus.setText("CANCELLED");
                        lblDetailStatus.setForeground(new Color(239, 68, 68)); // Crimson red
                        btnConfirmCancel.setEnabled(false); // Already cancelled
                    }
                    
                } else {
                    // Reset details display
                    resetCancellationDetails();
                    JOptionPane.showMessageDialog(MainApp.this, 
                            "No reservation found for PNR: " + pnr, 
                            "Not Found", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        };

        btnSearchCancel.addActionListener(searchAction);
        txtCancelPnr.addActionListener(searchAction);

        // CONFIRM CANCELLATION (OK BUTTON) ACTION LISTENER
        btnConfirmCancel.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (activeCancelTicket == null) return;

                int confirm = JOptionPane.showConfirmDialog(MainApp.this,
                        "Are you sure you want to cancel PNR " + activeCancelTicket.getPnr() + "?",
                        "Confirm Cancellation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

                if (confirm == JOptionPane.YES_OPTION) {
                    // Execute SQL cancel
                    boolean success = DatabaseHelper.cancelReservation(activeCancelTicket.getPnr());
                    if (success) {
                        JOptionPane.showMessageDialog(MainApp.this,
                                "Ticket Cancelled Successfully.\nRefund processed (if applicable).",
                                "Cancellation Confirmed", JOptionPane.INFORMATION_MESSAGE);
                        
                        // Reload data in cancel details view
                        btnSearchCancel.doClick();
                        
                        // Reload data in global table
                        refreshBookingsTable();
                    } else {
                        JOptionPane.showMessageDialog(MainApp.this,
                                "Error cancelling reservation in database.",
                                "Database Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        return panel;
    }

    private void resetCancellationDetails() {
        activeCancelTicket = null;
        lblDetailPnr.setText("---");
        lblDetailName.setText("---");
        lblDetailTrain.setText("---");
        lblDetailClass.setText("---");
        lblDetailDate.setText("---");
        lblDetailRoute.setText("---");
        lblDetailStatus.setText("---");
        lblDetailStatus.setForeground(UIManager.getColor("Label.foreground"));
        btnConfirmCancel.setEnabled(false);
    }

    /**
     * Tab 3: Create the database table viewer for all reservations.
     */
    private JPanel createViewBookingsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));

        // Create the JTable model columns
        String[] columns = {"PNR", "Passenger Name", "Train No", "Train Name", "Class", "Date", "From", "To", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Prevent cells from being directly editable in JTable
            }
        };

        bookingsTable = new JTable(tableModel);
        bookingsTable.setFont(new Font("Outfit", Font.PLAIN, 12));
        bookingsTable.setRowHeight(25);
        bookingsTable.getTableHeader().setFont(new Font("Outfit", Font.BOLD, 12));
        bookingsTable.setShowGrid(true);
        bookingsTable.setGridColor(new Color(60, 63, 65));

        JScrollPane scrollPane = new JScrollPane(bookingsTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Control Panel (Refresh button + search filters)
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        controlPanel.setBackground(new Color(30, 31, 34));

        JButton btnRefresh = new JButton("Refresh Table");
        btnRefresh.setFont(new Font("Outfit", Font.BOLD, 12));
        btnRefresh.putClientProperty("JButton.buttonType", "roundRect");
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(e -> refreshBookingsTable());

        controlPanel.add(btnRefresh);
        panel.add(controlPanel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Reads all tickets from SQLite and updates the JTable UI.
     */
    private void refreshBookingsTable() {
        if (tableModel == null) return;
        
        // Clear all existing rows in the JTable model
        tableModel.setRowCount(0);
        
        // Fetch all reservations from the SQLite DB
        List<DatabaseHelper.Ticket> tickets = DatabaseHelper.getAllReservations();
        
        // Populate the JTable model rows
        for (DatabaseHelper.Ticket ticket : tickets) {
            Object[] row = {
                ticket.getPnr(),
                ticket.getPassengerName(),
                ticket.getTrainNumber(),
                ticket.getTrainName(),
                ticket.getClassType(),
                ticket.getJourneyDate(),
                ticket.getFromLocation(),
                ticket.getToLocation(),
                ticket.getStatus()
            };
            tableModel.addRow(row);
        }
    }

    /**
     * Main application runner.
     */
    public static void main(String[] args) {
        // Set up the FlatLaf theme (Dark theme) for a premium, modern Look & Feel
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (Exception e) {
            System.err.println("FlatLaf Theme failed to initialize. Falling back to default system L&F.");
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        // Initialize SQLite database and load the schema + admin credentials
        DatabaseHelper.initializeDatabase();

        // Start GUI on the Event Dispatch Thread (Thread-safe Swing execution)
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                MainApp frame = new MainApp();
                frame.setVisible(true);
            }
        });
    }
}
