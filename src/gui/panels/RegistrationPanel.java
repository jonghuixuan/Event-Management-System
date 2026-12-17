package gui.panels;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

import javax.swing.*;

import gui.MainFrame;
import gui.components.DesignColour;
import gui.components.RoundedButton;
import model.User;
import service.EventManagementService;
import model.Attendee;
import model.Event;
import model.Ticket;
import model.TicketClass;

public class RegistrationPanel extends JPanel {
    
    private MainFrame mainFrame;
    
    // Components
    private JTextField searchField;
    private JScrollPane scrollPane;
    private JPanel listPanel;
    private JLabel noEventsLabel;
    private JLabel loadingLabel;

    // Service
    private EventManagementService eventService;

    public RegistrationPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.eventService = mainFrame.getEventService();
        
        setLayout(null);
        setBackground(new Color(35, 35, 35));
        
        initRegistrationUI();
        
        // Handle resize
        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int w = getWidth();
                int h = getHeight();
                
                if (searchField != null) {
                    searchField.setBounds(40, 110, w - 80, 55);
                }
                if (scrollPane != null) {
                    scrollPane.setBounds(40, 200, w - 80, h - 260);
                }
                if(noEventsLabel != null) {
                    noEventsLabel.setBounds(40, 250, w - 80, 50);
                }
                if(loadingLabel != null) {
                    loadingLabel.setBounds(40, 250, w - 80, 50);
                }
                revalidate();
                repaint();
            }
        });
    }
    
    private void initRegistrationUI() {
        // Title
        JLabel title = new JLabel("My Registration");
        title.setFont(new Font("Arial", Font.PLAIN, 42));
        title.setForeground(Color.WHITE);
        title.setBounds(40, 30, 400, 50);
        add(title);
        
        // Search Field
        searchField = new JTextField();
        DesignColour.styleField(searchField);
        DesignColour.addPlaceholder(searchField, "Search Registered Events...");
        searchField.setBounds(40, 110, 860, 55);
        add(searchField);
        
        // Add search functionality
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filterEvents(searchField.getText());
            }
        });
        
        // Loading Label
        loadingLabel = new JLabel("Loading your registered events...", SwingConstants.CENTER);
        loadingLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        loadingLabel.setForeground(Color.LIGHT_GRAY);
        loadingLabel.setHorizontalAlignment(SwingConstants.CENTER);
        loadingLabel.setVisible(false);
        add(loadingLabel);

        // No Events Label
        noEventsLabel = new JLabel("No registered events found. Browse events to register!");
        noEventsLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        noEventsLabel.setForeground(Color.LIGHT_GRAY);
        noEventsLabel.setHorizontalAlignment(SwingConstants.CENTER);
        noEventsLabel.setVisible(false);
        add(noEventsLabel);
        
        // Event List Panel
        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(new Color(35, 35, 35));
        
        scrollPane = new JScrollPane(listPanel);
        scrollPane.setBounds(40, 200, 880, 550);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(new Color(35, 35, 35));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane);

        // Load events from service
        loadRegisteredEvents();
    }
    
    private void loadRegisteredEvents() {
        // Clear existing
        listPanel.removeAll();

        // Show loading
        loadingLabel.setVisible(true);
        scrollPane.setVisible(false);
        noEventsLabel.setVisible(false);
        
        // Get current user
        User currentUser = mainFrame.getCurrentUser();
        
        if (currentUser == null) {
            loadingLabel.setVisible(false);
            showNoEventsMessage("Please login to view your registered events");
            return;
        }
        
        // Get attendee ID 
        int attendeeId;
        if (currentUser instanceof Attendee) {
            attendeeId = ((Attendee) currentUser).getAttendeeId();
        } else {
            loadingLabel.setVisible(false);
            showNoEventsMessage("Only attendees can view registered events");
            return;
        }
        
        // Get events registered by the current user
        List<Event> registeredEvents = eventService.getEventsByAttendee(attendeeId);

        // Add null check
        if (registeredEvents == null) {
            registeredEvents = new ArrayList<>();
        }

        // FILTER OUT COMPLETED EVENTS
        List<Event> activeEvents = new ArrayList<>();
        for (Event event : registeredEvents) {
            if (!event.isCompleted() && !"COMPLETED".equals(event.getStatus())) {
                activeEvents.add(event);
            }
        }
        
        loadingLabel.setVisible(false);

        if (activeEvents == null || activeEvents.isEmpty()) {
            showNoEventsMessage("You haven't registered for any active events.\nCompleted events are not shown here.");
            return;
        }
        
        // Hide no events message
        noEventsLabel.setVisible(false);
        if (scrollPane != null) {
            scrollPane.setVisible(true);
        }
        
        // Add each event to the panel
        for (Event event : activeEvents) {
            listPanel.add(createEventRow(event));
            listPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        }
        
        listPanel.revalidate();
        listPanel.repaint();
    }

    private void showNoEventsMessage(String message) {
        noEventsLabel.setText("<html><div style='text-align: center;'>" + message + "</div></html>");
        noEventsLabel.setVisible(true);
        if (scrollPane != null) {
            scrollPane.setVisible(false);
        }
    }
    
    private void filterEvents(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            loadRegisteredEvents();
            return;
        }
        
        // Clear existing
        listPanel.removeAll();

        // Show loading
        loadingLabel.setVisible(true);
        scrollPane.setVisible(false);
        noEventsLabel.setVisible(false);
        
        // Get current user
        User currentUser = mainFrame.getCurrentUser();
        
        if (currentUser == null) {
            loadingLabel.setVisible(false);
            showNoEventsMessage("Please login to view your registered events");
            return;
        }
        
        // Get attendee ID
        int attendeeId;
        if (currentUser instanceof Attendee) {
            attendeeId = ((Attendee) currentUser).getAttendeeId();
        } else {
            loadingLabel.setVisible(false);
            showNoEventsMessage("Only attendees can view registered events");
            return;
        }

        // Get registered events and filter
        List<Event> registeredEvents = eventService.getEventsByAttendee(attendeeId);

        List<Event> activeEvents = new ArrayList<>();
        for (Event event : registeredEvents) {
            if (!event.isCompleted() && !"COMPLETED".equals(event.getStatus())) {
                activeEvents.add(event);
            }
        }
        
        loadingLabel.setVisible(false);

       if (activeEvents == null || activeEvents.isEmpty()) {
            showNoEventsMessage("You haven't registered for any active events.\nCompleted events are not shown here.");
            return;
        }

        String searchLower = searchText.toLowerCase().trim();
        boolean found = false;
        
        for (Event event : activeEvents) {
            if (event.getEventName().toLowerCase().contains(searchLower) ||
                event.getEventVenue().toLowerCase().contains(searchLower)) {
                listPanel.add(createEventRow(event));
                listPanel.add(Box.createRigidArea(new Dimension(0, 20)));
                found = true;
            }
        }
        
        if (!found) {
            JLabel noResult = new JLabel("No events match your search: " + searchText);
            noResult.setFont(new Font("Arial", Font.PLAIN, 16));
            noResult.setForeground(Color.LIGHT_GRAY);
            noResult.setHorizontalAlignment(SwingConstants.CENTER);
            noResult.setAlignmentX(Component.CENTER_ALIGNMENT);
            listPanel.add(noResult);
            if (scrollPane != null) {
                scrollPane.setVisible(true);
            }
            noEventsLabel.setVisible(false);
        } else {
            if (scrollPane != null) {
                scrollPane.setVisible(true);
            }
            noEventsLabel.setVisible(false);
        }
        
        listPanel.revalidate();
        listPanel.repaint();
    }
    
    private JPanel createEventRow(Event event) {
        // Get current user and tickets
        User currentUser = mainFrame.getCurrentUser();
        List<Ticket> ticketsForEvent = new ArrayList<>();
        double totalPaid = 0;
        boolean isCheckedIn = false;

        if (currentUser instanceof Attendee) {
            int attendeeId = ((Attendee) currentUser).getAttendeeId();
            ticketsForEvent = eventService.getTicketsByAttendeeAndEvent(attendeeId, event.getEventId());
            
            // Calculate total amount paid
            for (Ticket ticket : ticketsForEvent) {
                totalPaid += ticket.getPrice();
                if (ticket.isCheckedIn()) {
                    isCheckedIn = true;
                }
            }
        }
        
        int ticketCount = ticketsForEvent.size();
        // Base height 300, add 25 for each additional ticket beyond 1
        int rowHeight = 300 + (Math.max(0, ticketCount - 1) * 25);
        rowHeight = Math.min(rowHeight, 500);
        
        JPanel row = new JPanel(null);
        row.setMaximumSize(new Dimension(2000, rowHeight));
        row.setPreferredSize(new Dimension(900, rowHeight));
        row.setBackground(new Color(45, 45, 45));
        row.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JPanel imgBox = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(60, 60, 60));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 50));
                g2.setColor(Color.WHITE);
                String icon = getEventIcon(event.getEventType().name());
                g2.drawString(icon, getWidth() / 2 - 25, getHeight() / 2 + 15);
            }
        };
        imgBox.setBounds(10, 10, 180, rowHeight - 20);
        row.add(imgBox);
        
        // Define x and y for positioning
        int x = 210;
        int y = 15;
        
        // Event Title
        JLabel name = new JLabel(event.getEventName());
        name.setFont(new Font("Arial", Font.BOLD, 20));
        name.setForeground(Color.WHITE);
        name.setBounds(x, y, 450, 30);
        row.add(name);
        y += 35;
        
        // Date
        JLabel tLbl = new JLabel("📅 " + event.getStartDate());
        tLbl.setFont(new Font("Arial", Font.PLAIN, 13));
        tLbl.setForeground(Color.LIGHT_GRAY);
        tLbl.setBounds(x, y, 300, 22);
        row.add(tLbl);
        y += 25;

        // Time
        JLabel timeLbl = new JLabel("⏰ " + event.getStartTime() + " - " + event.getEndTime());
        timeLbl.setFont(new Font("Arial", Font.PLAIN, 13));
        timeLbl.setForeground(Color.LIGHT_GRAY);
        timeLbl.setBounds(x, y, 350, 22);
        row.add(timeLbl);
        y += 25;

        // Location
        JLabel lLbl = new JLabel("📍 " + event.getEventVenue());
        lLbl.setFont(new Font("Arial", Font.PLAIN, 13));
        lLbl.setForeground(Color.LIGHT_GRAY);
        lLbl.setBounds(x, y, 400, 22);
        row.add(lLbl);
        y += 25;

        // Total Amount Paid (for all tickets)
        JLabel totalPaidLabel = new JLabel("💰 Total Paid: RM " + String.format("%.2f", totalPaid));
        totalPaidLabel.setFont(new Font("Arial", Font.BOLD, 14));
        totalPaidLabel.setForeground(new Color(46, 204, 113));
        totalPaidLabel.setBounds(x, y, 250, 25);
        row.add(totalPaidLabel);
        y += 30;
        
        if (!ticketsForEvent.isEmpty()) {
            // Show multiple booking IDs and seats
            JLabel bookingHeader = new JLabel("🎫 Booking Details:");
            bookingHeader.setFont(new Font("Arial", Font.BOLD, 13));
            bookingHeader.setForeground(Color.WHITE);
            bookingHeader.setBounds(x, y, 150, 22);
            row.add(bookingHeader);
            y += 22;
            
            // Create a panel for multiple tickets
            JPanel ticketsPanel = new JPanel();
            ticketsPanel.setLayout(new BoxLayout(ticketsPanel, BoxLayout.Y_AXIS));
            ticketsPanel.setBackground(new Color(45, 45, 45));
            ticketsPanel.setBounds(x, y, 550, Math.min(ticketsForEvent.size() * 25, 150));
            
            for (Ticket ticket : ticketsForEvent) {
                JPanel ticketInfoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
                ticketInfoPanel.setBackground(new Color(45, 45, 45));
                
                JLabel bookingLabel = new JLabel("Booking: " + ticket.getBookingId());
                bookingLabel.setFont(new Font("Arial", Font.PLAIN, 11));
                bookingLabel.setForeground(new Color(52, 152, 219));
                ticketInfoPanel.add(bookingLabel);
                
                ticketInfoPanel.add(Box.createRigidArea(new Dimension(10, 0)));
                
                String seatNum = ticket.getSeatNumber();
                if (seatNum == null || seatNum.isEmpty() || seatNum.equals("true")) {
                    seatNum = "Not assigned";
                }
                
                JLabel seatLabel = new JLabel("Seat: " + seatNum);
                seatLabel.setFont(new Font("Arial", Font.PLAIN, 11));
                seatLabel.setForeground(new Color(46, 204, 113));
                ticketInfoPanel.add(seatLabel);
                
                ticketInfoPanel.add(Box.createRigidArea(new Dimension(10, 0)));
                
                JLabel priceLabel = new JLabel("RM " + String.format("%.2f", ticket.getPrice()));
                priceLabel.setFont(new Font("Arial", Font.PLAIN, 11));
                priceLabel.setForeground(new Color(255, 215, 0));
                ticketInfoPanel.add(priceLabel);

                ticketsPanel.add(ticketInfoPanel);
            }
            
            row.add(ticketsPanel);
            y += Math.min(ticketsForEvent.size() * 25, 150);
            y += 10;
        } else {
            // No tickets found
            JLabel noTicketsLabel = new JLabel("No ticket information available");
            noTicketsLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            noTicketsLabel.setForeground(Color.RED);
            noTicketsLabel.setBounds(x, y, 250, 22);
            row.add(noTicketsLabel);
            y += 30;
        }
        
        // Check if event is today and not completed
        boolean isToday = event.getStartDateTime().toLocalDate().equals(java.time.LocalDate.now());
        boolean isCompleted = "COMPLETED".equals(event.getStatus());
        
        // Buttons - position them at the bottom of the card
        int buttonY = rowHeight - 50;
        int buttonX = x;
        
        // Check-in button (only for today's events, not completed)
        if (isToday && !isCompleted && !isCheckedIn && ticketCount > 0) {
            RoundedButton checkInBtn = new RoundedButton("Check In");
            checkInBtn.setBounds(buttonX, buttonY, 100, 32);
            checkInBtn.setNormalBgColor(new Color(46, 204, 113));
            checkInBtn.setSelectedBgColor(new Color(39, 174, 96));
            checkInBtn.setForeground(Color.WHITE);
            checkInBtn.addActionListener(e -> showCheckInDialog(event));
            row.add(checkInBtn);
            buttonX += 115;
        }
        
        // Status badge for check-in (if checked in)
        if (isCheckedIn) {
            JLabel checkedInLabel = new JLabel("✓ CHECKED IN");
            checkedInLabel.setFont(new Font("Arial", Font.BOLD, 12));
            checkedInLabel.setForeground(new Color(46, 204, 113));
            checkedInLabel.setBounds(750, 50, 100, 25);
            row.add(checkedInLabel);
        }
        
        RoundedButton viewBtn = new RoundedButton("View Details");
        viewBtn.setBounds(buttonX, buttonY, 110, 32);
        viewBtn.setNormalBgColor(new Color(52, 152, 219));
        viewBtn.setForeground(Color.WHITE);
        viewBtn.addActionListener(e -> showEventDetails(event));
        row.add(viewBtn);
        buttonX += 125;
        
        RoundedButton cancelBtn = new RoundedButton("Cancel");
        cancelBtn.setBounds(buttonX, buttonY, 90, 32);
        cancelBtn.setNormalBgColor(new Color(231, 76, 60));
        cancelBtn.setForeground(Color.WHITE);

        if (isCheckedIn) {
            cancelBtn.setEnabled(false);
            cancelBtn.setToolTipText("Cannot cancel - already checked in");
            cancelBtn.setNormalBgColor(new Color(149, 165, 166)); // Gray color
        }
        
        int ticketCountForCancel = ticketsForEvent.size();
        String cancelMessage = ticketCountForCancel > 1 
            ? "Cancel all " + ticketCountForCancel + " registrations for\n\"" + event.getEventName() + "\"?"
            : "Cancel registration for\n\"" + event.getEventName() + "\"?";
        
        cancelBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, 
                cancelMessage,
                "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                cancelRegistration(event);
            }
        });
        row.add(cancelBtn);
        
        return row;
    }

    private void showCheckInDialog(Event event) {
        AttendanceCodeDialog dialog = new AttendanceCodeDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this), 
            event.getEventName()
        );
        dialog.setVisible(true);
        
        if (dialog.isConfirmed()) {
            String enteredCode = dialog.getEnteredCode();
            String actualCode = event.getAttendanceCode();
            
            if (actualCode != null && actualCode.equals(enteredCode)) {
                User currentUser = mainFrame.getCurrentUser();
                if (currentUser instanceof Attendee) {
                    int attendeeId = ((Attendee) currentUser).getAttendeeId();
                    boolean success = eventService.attendeeCheckIn(attendeeId, event.getEventId(), enteredCode);
                    
                    if (success) {
                        JOptionPane.showMessageDialog(this,
                            "✅ Check-in successful!\nWelcome to " + event.getEventName(),
                            "Check-In Success",
                            JOptionPane.INFORMATION_MESSAGE);
                        // Refresh the panel to update button and status
                        refreshData();
                    } else {
                        JOptionPane.showMessageDialog(this,
                            "❌ Check-in failed. You may have already checked in.",
                            "Check-In Failed",
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this,
                    "❌ Invalid attendance code!\nPlease try again.",
                    "Check-In Failed",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private String getEventIcon(String eventType) {
        switch (eventType) {
            case "CONFERENCE": return "💼";
            case "CONCERT": return "🎸";
            case "WORKSHOP": return "💻";
            case "SEMINAR": return "📚";
            default: return "🎉";
        }
    }

    private double getEventPrice(Event event) {
        List<TicketClass> ticketClasses = eventService.getTicketClassesForEvent(event.getEventId());
        if (ticketClasses != null && !ticketClasses.isEmpty()) {
            return ticketClasses.stream()
                .mapToDouble(TicketClass::getPrice)
                .min()
                .orElse(0.0);
        }
        return 0.0;
    }

    private void cancelRegistration(Event eventToCancel) {
        User currentUser = mainFrame.getCurrentUser();
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "Please login first!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int attendeeId = ((Attendee) currentUser).getAttendeeId();
        
        // Check if already checked in
        boolean isCheckedIn = eventService.isAttendeeCheckedIn(attendeeId, eventToCancel.getEventId());
        
        if (isCheckedIn) {
            JOptionPane.showMessageDialog(this, 
                "❌ Cannot cancel registration.\nYou have already checked in to this event.",
                "Cancellation Not Allowed",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Get count of tickets for this event
        List<Ticket> tickets = eventService.getTicketsByAttendeeAndEvent(attendeeId, eventToCancel.getEventId());
        int ticketCount = tickets.size();
        
        String message = ticketCount > 1 
            ? "Are you sure you want to cancel ALL " + ticketCount + " registrations for\n\"" + eventToCancel.getEventName() + "\"?\n\nThis action cannot be undone."
            : "Are you sure you want to cancel registration for\n\"" + eventToCancel.getEventName() + "\"?\n\nThis action cannot be undone.";
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            message,
            "Cancel Registration", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = eventService.cancelRegistration(attendeeId, eventToCancel.getEventId());
            
            if (success) {
                eventService.verifyTicketCounts(eventToCancel.getEventId());
                JOptionPane.showMessageDialog(this, 
                    "✅ Successfully cancelled " + (ticketCount > 1 ? ticketCount + " registrations" : "registration") + " for:\n" + eventToCancel.getEventName(),
                    "Registration Cancelled",
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Refresh ALL panels that display event/ticket data
                loadRegisteredEvents(); // Refresh this panel
                
                // Refresh EventsPanel to update ticket counts
                EventsPanel eventsPanel = mainFrame.getEventsPanel();
                if (eventsPanel != null) {
                    eventsPanel.refreshEvents();
                }
                
                // Refresh UserManagementPanel if it exists (Organizer view)
                Component[] components = mainFrame.getMainContentPanel().getComponents();
                for (Component comp : components) {
                    if (comp instanceof UserManagementPanel) {
                        ((UserManagementPanel) comp).refreshData();
                        break;
                    }
                }
                
            } else {
                JOptionPane.showMessageDialog(this, 
                    "❌ Failed to cancel registration. Please try again.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showEventDetails(Event event) {
        User currentUser = mainFrame.getCurrentUser();
        if (currentUser == null || !(currentUser instanceof Attendee)) {
            JOptionPane.showMessageDialog(this, "Please login as attendee!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int attendeeId = ((Attendee) currentUser).getAttendeeId();
        List<Ticket> tickets = eventService.getTicketsByAttendeeAndEvent(attendeeId, event.getEventId());
        
        // Create details dialog
        JDialog detailsDialog = new JDialog(SwingUtilities.getWindowAncestor(this), "My Registration Details", Dialog.ModalityType.APPLICATION_MODAL);
        detailsDialog.setSize(500, 500);
        detailsDialog.setLocationRelativeTo(this);
        detailsDialog.setLayout(new BorderLayout());
        detailsDialog.getContentPane().setBackground(new Color(35, 35, 35));
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(new Color(35, 35, 35));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Event Name
        JLabel nameLabel = new JLabel(event.getEventName());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 24));
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(nameLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Event details panel
        JPanel detailsPanel = new JPanel(new GridBagLayout());
        detailsPanel.setBackground(new Color(35, 35, 35));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        addDetailRow(detailsPanel, "📅 Start:", event.getStartDate() + " at " + event.getStartTime(), gbc);
        addDetailRow(detailsPanel, "⏰ Ends:", event.getEndDate() + " at " + event.getEndTime(), gbc);
        addDetailRow(detailsPanel, "📍 Location:", event.getEventVenue(), gbc);
        
        contentPanel.add(detailsPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Tickets section
        JLabel ticketsHeader = new JLabel("Your Tickets:");
        ticketsHeader.setFont(new Font("Arial", Font.BOLD, 16));
        ticketsHeader.setForeground(Color.WHITE);
        ticketsHeader.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(ticketsHeader);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        // Display all tickets
        for (Ticket ticket : tickets) {
            JPanel ticketCard = new JPanel(new GridBagLayout());
            ticketCard.setBackground(Color.WHITE);
            ticketCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 60)),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
            ));
            ticketCard.setAlignmentX(Component.CENTER_ALIGNMENT);
            
            GridBagConstraints tGbc = new GridBagConstraints();
            tGbc.anchor = GridBagConstraints.WEST;
            tGbc.insets = new Insets(5, 5, 5, 5);
            
            tGbc.gridx = 0;
            tGbc.gridy = 0;
            ticketCard.add(new JLabel("Booking ID:"), tGbc);
            tGbc.gridx = 1;
            ticketCard.add(new JLabel(ticket.getBookingId()), tGbc);
            
            tGbc.gridx = 0;
            tGbc.gridy = 1;
            ticketCard.add(new JLabel("Seat Number:"), tGbc);
            tGbc.gridx = 1;
            String seatNum = ticket.getSeatNumber();
            if (seatNum == null || seatNum.isEmpty() || seatNum.equals("true")) {
                seatNum = "Not assigned";
            }
            ticketCard.add(new JLabel(seatNum), tGbc);
            
            tGbc.gridx = 0;
            tGbc.gridy = 2;
            ticketCard.add(new JLabel("Ticket Type:"), tGbc);
            tGbc.gridx = 1;
            ticketCard.add(new JLabel(ticket.getClassType().getDisplayName()), tGbc);
            
            tGbc.gridx = 0;
            tGbc.gridy = 3;
            ticketCard.add(new JLabel("Price:"), tGbc);
            tGbc.gridx = 1;
            ticketCard.add(new JLabel(String.format("RM %.2f", ticket.getPrice())), tGbc);
            
            contentPanel.add(ticketCard);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }
        
        // Close button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(new Color(35, 35, 35));
        
        RoundedButton closeBtn = new RoundedButton("Close");
        closeBtn.setNormalBgColor(new Color(52, 152, 219));
        closeBtn.setPreferredSize(new Dimension(120, 40));
        closeBtn.addActionListener(e -> detailsDialog.dispose());
        buttonPanel.add(closeBtn);
        
        contentPanel.add(buttonPanel);
        
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        detailsDialog.add(scrollPane, BorderLayout.CENTER);
        detailsDialog.setVisible(true);
    }

    private void addDetailRow(JPanel panel, String label, String value, GridBagConstraints gbc) {
        gbc.gridy++;
        gbc.gridx = 0;
        
        JLabel labelLbl = new JLabel(label);
        labelLbl.setFont(new Font("Arial", Font.BOLD, 13));
        labelLbl.setForeground(DesignColour.HEADER_GRAY);
        panel.add(labelLbl, gbc);
        
        gbc.gridx = 1;
        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Arial", Font.PLAIN, 13));
        valueLbl.setForeground(Color.WHITE);
        panel.add(valueLbl, gbc);
    }
    
    public void refreshData() {
        User currentUser = mainFrame.getCurrentUser();
        eventService.forceReloadTickets();
        eventService.updateCompletedEvents();
        loadRegisteredEvents();
        revalidate();
        repaint();
    }

}