package gui.panels;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

import gui.MainFrame;
import gui.components.DesignColour;
import gui.components.RoundedButton;
import model.Attendee;
import model.Event;
import model.Ticket;
import model.TicketClass;
import model.User;
import service.EventManagementService;
import java.util.List;

public class EventRegistrationDialog extends JDialog {
    
    private MainFrame mainFrame;
    private Event event;
    private EventManagementService eventService;
    private JComboBox<String> ticketClassCombo;
    private List<TicketClass> ticketClasses;
    private JLabel priceLabel;
    private JLabel availabilityLabel;
    private JComboBox<String> paymentCombo;
    private JTextField cardNumberField;
    private JTextField expiryField;
    private JTextField cvvField;
    private JPanel cardDetailsPanel;
    private JSpinner quantitySpinner;
    private JLabel totalPriceLabel;
    private double currentPrice = 0;
    private int currentAvailable = 0;
    private boolean isAlreadyRegistered;
    
    public EventRegistrationDialog(MainFrame mainFrame, Event event) {
        super(mainFrame, "Event Details", true);
        this.mainFrame = mainFrame;
        this.event = event;
        this.eventService = mainFrame.getEventService();
        
        // In EventRegistrationDialog constructor or before showing
        if (eventService.isEventSoldOut(event.getEventId())) {
            JOptionPane.showMessageDialog(this,
                "❌ Sorry, this event is sold out!\n\nNo tickets are available.",
                "Event Sold Out",
                JOptionPane.WARNING_MESSAGE);
            dispose();
            return;
        }

        if (event.isCompleted()) {
            JOptionPane.showMessageDialog(this,
                "❌ This event has been completed.\n\nNo new registrations are accepted.",
                "Event Completed",
                JOptionPane.WARNING_MESSAGE);
            dispose();
            return;
        }

        checkRegistrationStatus();

        initUI();
        
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(mainFrame);
    }
    
    private void initUI() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(35, 35, 35));
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(new Color(35, 35, 35));
        
        mainPanel.add(createHeaderPanel());
        mainPanel.add(createDetailsPanel());
        mainPanel.add(createTicketSelectionPanel());
        mainPanel.add(createPaymentPanel());
        mainPanel.add(createButtonPanel());
        
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(211, 211, 211));
        header.setPreferredSize(new Dimension(550, 130));
        
        // Close button - top right
        JLabel closeBtn = new JLabel("✕");
        closeBtn.setFont(new Font("Arial", Font.BOLD, 20));
        closeBtn.setForeground(Color.BLACK);
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { dispose(); }
        });
        
        JPanel closePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        closePanel.setBackground(new Color(211, 211, 211));
        closePanel.add(closeBtn);
        header.add(closePanel, BorderLayout.NORTH);
        
        // Title panel - center
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(new Color(211, 211, 211));
        titlePanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        
        JLabel title = new JLabel(event.getEventName());
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(Color.BLACK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        titlePanel.add(title);
        titlePanel.add(Box.createRigidArea(new Dimension(0, 5)));
        
        JLabel subTitle = new JLabel(event.getEventType().getDisplayName());
        subTitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subTitle.setForeground(Color.DARK_GRAY);
        subTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        titlePanel.add(subTitle);
        
        header.add(titlePanel, BorderLayout.CENTER);
        
        return header;
    }
    
    private JPanel createDetailsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(35, 35, 35));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        addDetailRow(panel, "📅 Start:", event.getStartDate() + " at " + event.getStartTime());
        addDetailRow(panel, "⏰ Ends:", event.getEndDate() + " at " + event.getEndTime());
        addDetailRow(panel, "📍 Location:", event.getEventVenue());
        addDetailRow(panel, "👥 Capacity:", event.getEventCapacity() + " people");
        
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        JLabel descHeader = new JLabel("Description:");
        descHeader.setFont(new Font("Arial", Font.BOLD, 14));
        descHeader.setForeground(Color.WHITE);
        descHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(descHeader);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        
        String descText = event.getEventDescription() != null && !event.getEventDescription().isEmpty() 
                         ? event.getEventDescription() : "No description available.";
        JTextArea descArea = new JTextArea(descText);
        descArea.setFont(new Font("Arial", Font.PLAIN, 12));
        descArea.setForeground(Color.LIGHT_GRAY);
        descArea.setBackground(new Color(35, 35, 35));
        descArea.setEditable(false);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        descArea.setMaximumSize(new Dimension(480, 60));
        panel.add(descArea);
        
        return panel;
    }
    
    private void addDetailRow(JPanel panel, String label, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(new Color(35, 35, 35));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(480, 25));
        
        JLabel labelLbl = new JLabel(label);
        labelLbl.setFont(new Font("Arial", Font.BOLD, 13));
        labelLbl.setForeground(DesignColour.HEADER_GRAY);
        labelLbl.setPreferredSize(new Dimension(100, 25));
        
        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Arial", Font.PLAIN, 13));
        valueLbl.setForeground(Color.WHITE);
        
        row.add(labelLbl, BorderLayout.WEST);
        row.add(valueLbl, BorderLayout.CENTER);
        
        panel.add(row);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
    }
    
    private JPanel createTicketSelectionPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(35, 35, 35));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel header = new JLabel("Select Ticket Type:");
        header.setFont(new Font("Arial", Font.BOLD, 14));
        header.setForeground(Color.WHITE);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(header);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        ticketClasses = eventService.getTicketClassesForEvent(event.getEventId());
        
        if (ticketClasses != null && !ticketClasses.isEmpty()) {
            List<TicketClass> availableClasses = ticketClasses.stream()
                .filter(tc -> tc.isActive() && tc.getAvailableCount() > 0)
                .toList();
            
            if (availableClasses.isEmpty()) {
                JLabel noTickets = new JLabel("No tickets available");
                noTickets.setForeground(Color.RED);
                noTickets.setAlignmentX(Component.LEFT_ALIGNMENT);
                panel.add(noTickets);
                return panel;
            }
            
            // Ticket type row
            JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            typePanel.setBackground(new Color(35, 35, 35));
            typePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
            
            JLabel typeLabel = new JLabel("Ticket Type:");
            typeLabel.setFont(new Font("Arial", Font.PLAIN, 13));
            typeLabel.setForeground(Color.WHITE);
            typeLabel.setPreferredSize(new Dimension(100, 30));
            typePanel.add(typeLabel);
            
            String[] ticketTypes = availableClasses.stream()
                .map(tc -> tc.getType().getDisplayName())
                .toArray(String[]::new);
            
            ticketClassCombo = new JComboBox<>(ticketTypes);
            ticketClassCombo.setBackground(Color.WHITE);
            ticketClassCombo.setPreferredSize(new Dimension(150, 32));
            ticketClassCombo.addActionListener(e -> updateTicketInfo(availableClasses));
            typePanel.add(ticketClassCombo);
            
            typePanel.add(Box.createRigidArea(new Dimension(10, 0)));
            
            priceLabel = new JLabel();
            priceLabel.setFont(new Font("Arial", Font.BOLD, 14));
            priceLabel.setForeground(new Color(46, 204, 113));
            typePanel.add(priceLabel);
            
            panel.add(typePanel);
            panel.add(Box.createRigidArea(new Dimension(0, 10)));
            
            // Quantity row
            JPanel quantityPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            quantityPanel.setBackground(new Color(35, 35, 35));
            quantityPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
            
            JLabel quantityLabel = new JLabel("Quantity:");
            quantityLabel.setFont(new Font("Arial", Font.PLAIN, 13));
            quantityLabel.setForeground(Color.WHITE);
            quantityLabel.setPreferredSize(new Dimension(100, 30));
            quantityPanel.add(quantityLabel);
            
            SpinnerModel spinnerModel = new SpinnerNumberModel(1, 1, 10, 1);
            quantitySpinner = new JSpinner(spinnerModel);
            quantitySpinner.setPreferredSize(new Dimension(80, 32));
            quantitySpinner.addChangeListener(e -> updateTotalPrice());
            quantityPanel.add(quantitySpinner);
            
            panel.add(quantityPanel);
            panel.add(Box.createRigidArea(new Dimension(0, 10)));
            
            // Total row
            JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            totalPanel.setBackground(new Color(35, 35, 35));
            totalPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
            
            JLabel totalLabel = new JLabel("Total Amount:");
            totalLabel.setFont(new Font("Arial", Font.BOLD, 14));
            totalLabel.setForeground(Color.WHITE);
            totalLabel.setPreferredSize(new Dimension(100, 30));
            totalPanel.add(totalLabel);
            
            totalPriceLabel = new JLabel("RM 0.00");
            totalPriceLabel.setFont(new Font("Arial", Font.BOLD, 16));
            totalPriceLabel.setForeground(new Color(46, 204, 113));
            totalPanel.add(totalPriceLabel);
            
            panel.add(totalPanel);
            panel.add(Box.createRigidArea(new Dimension(0, 10)));
            
            // Availability label
            availabilityLabel = new JLabel();
            availabilityLabel.setFont(new Font("Arial", Font.PLAIN, 11));
            availabilityLabel.setForeground(Color.LIGHT_GRAY);
            availabilityLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(availabilityLabel);
            
            updateTicketInfo(availableClasses);
        }
        
        return panel;
    }
    
    private void updateTicketInfo(List<TicketClass> availableClasses) {
        int selectedIndex = ticketClassCombo.getSelectedIndex();
        if (selectedIndex >= 0 && selectedIndex < availableClasses.size()) {
            TicketClass selected = availableClasses.get(selectedIndex);
            currentPrice = selected.getPrice();
            currentAvailable = selected.getAvailableCount();
            priceLabel.setText(String.format("RM %.2f", currentPrice));
            availabilityLabel.setText(currentAvailable + " tickets available");
            
            SpinnerNumberModel model = (SpinnerNumberModel) quantitySpinner.getModel();
            int maxQuantity = Math.min(currentAvailable, 10); // Max 10 tickets per purchase
            model.setMaximum(maxQuantity);
            if ((Integer) model.getValue() > maxQuantity) {
                model.setValue(1);
            }
            updateTotalPrice();
        }
    }
    
    private void updateTotalPrice() {
        int quantity = (Integer) quantitySpinner.getValue();
        double total = currentPrice * quantity;
        totalPriceLabel.setText(String.format("RM %.2f", total));
    }
    
    private JPanel createPaymentPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(35, 35, 35));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel header = new JLabel("Payment Information:");
        header.setFont(new Font("Arial", Font.BOLD, 14));
        header.setForeground(Color.WHITE);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(header);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        // Payment method row
        JPanel methodPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        methodPanel.setBackground(new Color(35, 35, 35));
        methodPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel methodLabel = new JLabel("Payment Method:");
        methodLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        methodLabel.setForeground(Color.WHITE);
        methodLabel.setPreferredSize(new Dimension(100, 30));
        methodPanel.add(methodLabel);
        
        String[] methods = {"Credit Card", "Debit Card", "Online Banking", "EWallet"};
        paymentCombo = new JComboBox<>(methods);
        paymentCombo.setBackground(Color.WHITE);
        paymentCombo.setPreferredSize(new Dimension(180, 32));
        paymentCombo.addActionListener(e -> toggleCardDetails());
        methodPanel.add(paymentCombo);
        
        panel.add(methodPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        // Card details panel
        cardDetailsPanel = new JPanel();
        cardDetailsPanel.setLayout(new BoxLayout(cardDetailsPanel, BoxLayout.Y_AXIS));
        cardDetailsPanel.setBackground(new Color(35, 35, 35));
        cardDetailsPanel.setVisible(true);
        cardDetailsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Card number row
        JPanel cardRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        cardRow.setBackground(new Color(35, 35, 35));
        
        JLabel cardLabel = new JLabel("Card Number:");
        cardLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        cardLabel.setForeground(Color.WHITE);
        cardLabel.setPreferredSize(new Dimension(100, 30));
        cardRow.add(cardLabel);
        
        cardNumberField = new JTextField(16);
        cardNumberField.setPreferredSize(new Dimension(200, 32));
        cardNumberField.setBackground(Color.WHITE);
        cardRow.add(cardNumberField);
        
        cardDetailsPanel.add(cardRow);
        cardDetailsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        
        // Expiry and CVV row - FIXED LAYOUT
        JPanel expiryRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        expiryRow.setBackground(new Color(35, 35, 35));
        
        JLabel expiryLabel = new JLabel("Expiry (MM/YY):");
        expiryLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        expiryLabel.setForeground(Color.WHITE);
        expiryLabel.setPreferredSize(new Dimension(100, 30));
        expiryRow.add(expiryLabel);
        
        expiryField = new JTextField(5);
        expiryField.setPreferredSize(new Dimension(80, 32));
        expiryField.setBackground(Color.WHITE);
        expiryField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                String text = expiryField.getText();
                
                // Only allow digits and backspace
                if (!Character.isDigit(c) && c != KeyEvent.VK_BACK_SPACE) {
                    e.consume();
                    return;
                }
                
                // Auto-add slash after 2 digits
                if (text.length() == 2 && Character.isDigit(c)) {
                    expiryField.setText(text + "/");
                    expiryField.setCaretPosition(expiryField.getText().length());
                    e.consume();
                }
                
                // Limit to 5 characters (MM/YY)
                if (text.length() >= 5 && c != KeyEvent.VK_BACK_SPACE) {
                    e.consume();
                }
            }
        });
        expiryRow.add(expiryField);
        
        expiryRow.add(Box.createRigidArea(new Dimension(20, 0)));
        
        JLabel cvvLabel = new JLabel("CVV:");
        cvvLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        cvvLabel.setForeground(Color.WHITE);
        expiryRow.add(cvvLabel);
        
        cvvField = new JTextField(3);
        cvvField.setPreferredSize(new Dimension(70, 32));
        cvvField.setBackground(Color.WHITE);
        expiryRow.add(cvvField);
        
        cardDetailsPanel.add(expiryRow);
        
        panel.add(cardDetailsPanel);
        
        return panel;
    }
    
    private void toggleCardDetails() {
        String selected = (String) paymentCombo.getSelectedItem();
        boolean isCard = selected.equals("Credit Card") || selected.equals("Debit Card");
        cardDetailsPanel.setVisible(isCard);
        
        if (!isCard) {
            cardNumberField.setText("");
            expiryField.setText("");
            cvvField.setText("");
        }
        
        setSize(900, getHeight());
        revalidate();
        repaint();
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(35, 35, 35));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        btnRow.setBackground(new Color(35, 35, 35));
        
        RoundedButton payBtn = new RoundedButton("Pay & Register");
        payBtn.setPreferredSize(new Dimension(160, 42));
        payBtn.setNormalBgColor(new Color(46, 204, 113));
        payBtn.setNormalTextColor(Color.WHITE);
        payBtn.addActionListener(e -> {
            if (validatePaymentDetails()) {
                int confirm = JOptionPane.showConfirmDialog(this, 
                    "Total: " + totalPriceLabel.getText() + "\nQuantity: " + quantitySpinner.getValue() + "\nProceed with payment?",
                    "Confirm Payment", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    processPayment();
                }
            }
        });
        btnRow.add(payBtn);
        
        RoundedButton cancelBtn = new RoundedButton("Cancel");
        cancelBtn.setPreferredSize(new Dimension(110, 42));
        cancelBtn.setNormalBgColor(new Color(149, 165, 166));
        cancelBtn.setNormalTextColor(Color.WHITE);
        cancelBtn.addActionListener(e -> dispose());
        btnRow.add(cancelBtn);
        
        panel.add(btnRow);
        
        return panel;
    }
    
    private void processPayment() {
        Attendee attendee = (Attendee) mainFrame.getCurrentUser();
        if (eventService.isAttendeeRegistered(event.getEventId(), attendee.getAttendeeId())) {
            JOptionPane.showMessageDialog(this,
                "❌ You have already registered for this event!\n\n" +
                "You can view your registration in 'My Registration' panel.",
                "Already Registered",
                JOptionPane.WARNING_MESSAGE);
            dispose();
            return;
        }
        int attendeeId = attendee.getAttendeeId();
        int quantity = (Integer) quantitySpinner.getValue();
        
        if (quantity > currentAvailable) {
            JOptionPane.showMessageDialog(this,
                "❌ Only " + currentAvailable + " tickets available for this ticket type.\n" +
                "Please reduce the quantity.",
                "Insufficient Tickets",
                JOptionPane.WARNING_MESSAGE);
            return;  // Stop the payment process
        }

        if (attendee.getEmail() == null || attendee.getEmail().isEmpty() ||
            attendee.getPhone() == null || attendee.getPhone().isEmpty()) {
            int response = JOptionPane.showConfirmDialog(this,
                "Your profile is missing email or phone information.\n" +
                "Please update your profile before registering.\n\n" +
                "Would you like to update your profile now?",
                "Incomplete Profile",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (response == JOptionPane.YES_OPTION) {
                dispose();
                mainFrame.showProfilePanel();
            }
            return;
        }
        
        List<TicketClass> availableClasses = ticketClasses.stream()
            .filter(tc -> tc.isActive() && tc.getAvailableCount() > 0)
            .toList();
        
        int selectedIndex = ticketClassCombo.getSelectedIndex();
        if (selectedIndex >= 0 && selectedIndex < availableClasses.size()) {
            TicketClass selected = availableClasses.get(selectedIndex);
            
            JDialog processingDialog = new JDialog(this, "Processing", true);
            processingDialog.setSize(300, 150);
            processingDialog.setLocationRelativeTo(this);
            processingDialog.setLayout(new BorderLayout());
            
            JLabel label = new JLabel("Processing payment...", SwingConstants.CENTER);
            label.setFont(new Font("Arial", Font.PLAIN, 14));
            processingDialog.add(label, BorderLayout.CENTER);
            
            JProgressBar progressBar = new JProgressBar();
            progressBar.setIndeterminate(true);
            processingDialog.add(progressBar, BorderLayout.SOUTH);
            
            final int finalQuantity = quantity;
            SwingWorker<List<Ticket>, Void> worker = new SwingWorker<>() {
                @Override
                protected List<Ticket> doInBackground() throws Exception {
                    Thread.sleep(1500);
                    List<Ticket> purchasedTickets = new java.util.ArrayList<>();
                    for (int i = 0; i < finalQuantity; i++) {
                        Ticket ticket = eventService.purchaseTicket(
                            attendeeId,
                            event.getEventId(),
                            selected.getType().getDisplayName(),
                            attendee.getUsername(),
                            attendee.getEmail(),
                            attendee.getPhone()
                        );
                        purchasedTickets.add(ticket);
                    }
                    return purchasedTickets;
                }
                
                @Override
                protected void done() {
                    processingDialog.dispose();
                    try {
                        List<Ticket> tickets = get();
                        StringBuilder message = new StringBuilder("✅ Payment Successful!\n\n");
                        message.append("Booking Details:\n");
                        for (Ticket ticket : tickets) {
                            message.append("• Booking ID: ").append(ticket.getBookingId())
                                .append(" | Seat: ").append(ticket.getSeatNumber()).append("\n");
                        }
                        message.append("\nTotal Tickets: ").append(tickets.size());
                        
                        JOptionPane.showMessageDialog(EventRegistrationDialog.this, 
                            message.toString(),
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                        
                        // Refresh both panels before closing
                        // 1. Refresh the EventsPanel to update ticket counts
                        EventsPanel eventsPanel = mainFrame.getEventsPanel();
                        if (eventsPanel != null) {
                            eventsPanel.refreshEvents();
                        }
                        
                        // 2. Refresh the RegistrationPanel to show the new tickets
                        Component[] components = mainFrame.getMainContentPanel().getComponents();
                        for (Component comp : components) {
                            if (comp instanceof RegistrationPanel) {
                                ((RegistrationPanel) comp).refreshData();
                                break;
                            }
                        }
                        
                        dispose();
                        mainFrame.showRegistrationPanel();
                        
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(EventRegistrationDialog.this, 
                            "Payment failed: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            
            worker.execute();
            processingDialog.setVisible(true);
        }
    }
    
    private boolean validatePaymentDetails() {
        String selectedMethod = (String) paymentCombo.getSelectedItem();
        boolean isCard = selectedMethod.equals("Credit Card") || selectedMethod.equals("Debit Card");
        
        if (isCard) {
            String cardNumber = cardNumberField.getText().trim().replaceAll("\\s", "");
            String expiry = expiryField.getText().trim();
            String cvv = cvvField.getText().trim();
            
            if (cardNumber.isEmpty() || cardNumber.length() < 16) {
                JOptionPane.showMessageDialog(this, "Please enter a valid 16-digit card number.", "Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            if (!expiry.matches("(0[1-9]|1[0-2])/[0-9]{2}")) {
                JOptionPane.showMessageDialog(this, "Please enter valid expiry date (MM/YY).", "Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }

            String[] expiryParts = expiry.split("/");
            int expiryMonth = Integer.parseInt(expiryParts[0]);
            int expiryYear = Integer.parseInt(expiryParts[1]);
            
            // Get current date
            java.time.YearMonth currentDate = java.time.YearMonth.now();
            int currentYear = currentDate.getYear() % 100; // Get last 2 digits of year
            int currentMonth = currentDate.getMonthValue();
            
            // Compare expiry date with current date
            if (expiryYear < currentYear || (expiryYear == currentYear && expiryMonth < currentMonth)) {
                JOptionPane.showMessageDialog(this, 
                    "❌ Card has expired!\n\n" +
                    "Expiry date: " + expiry + "\n" +
                    "Current date: " + String.format("%02d/%02d", currentMonth, currentYear) + "\n\n" +
                    "Please use a valid card.",
                    "Card Expired", 
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }

            if (cvv.isEmpty() || cvv.length() < 3) {
                JOptionPane.showMessageDialog(this, "Please enter a valid 3-digit CVV.", "Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }
        return true;
    }

    private void checkRegistrationStatus() {
        // Check if event is completed
        if (event.isCompleted()) {
            JOptionPane.showMessageDialog(this, 
                "This event has been completed and is no longer accepting registrations.",
                "Event Completed", JOptionPane.WARNING_MESSAGE);
            dispose();
            return;
        }
        
        User currentUser = mainFrame.getCurrentUser();
        if (currentUser instanceof Attendee) {
            Attendee attendee = (Attendee) currentUser;
            isAlreadyRegistered = eventService.isAttendeeRegistered(event.getEventId(), attendee.getAttendeeId());
            
            if (isAlreadyRegistered) {
                JOptionPane.showMessageDialog(this,
                    "You have already registered for this event!",
                    "Already Registered", JOptionPane.WARNING_MESSAGE);
                dispose();
            }
        }
    }

}