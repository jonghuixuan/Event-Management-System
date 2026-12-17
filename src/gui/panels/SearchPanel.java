package gui.panels;

import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.util.List;
import javax.swing.*;

import gui.MainFrame;
import gui.components.DesignColour;
import gui.components.RoundedButton;
import model.Event;
import model.TicketClass;
import model.Attendee;
import model.User;
import service.EventManagementService;

public class SearchPanel extends JPanel {
    
    private MainFrame mainFrame;
    private EventManagementService eventService;
    
    // Components
    private JTextField searchField;
    private JComboBox<String> filterCombo;
    private JPanel resultsPanel;
    private JScrollPane scrollPane;
    private JLabel noResultsLabel;
    private JLabel loadingLabel;
    
    public SearchPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.eventService = mainFrame.getEventService();
        
        setLayout(null);
        setBackground(new Color(35, 35, 35));
        
        initSearchUI();
        
        // Handle resize
        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int w = getWidth();
                int h = getHeight();
                
                if (searchField != null) {
                    searchField.setBounds(40, 110, w - 80, 55);
                }
                if (filterCombo != null) {
                    filterCombo.setBounds(40, 175, 200, 35);
                }
                if (scrollPane != null) {
                    scrollPane.setBounds(40, 230, w - 80, h - 290);
                }
                if (noResultsLabel != null) {
                    noResultsLabel.setBounds(40, 300, w - 80, 50);
                }
                if (loadingLabel != null) {
                    loadingLabel.setBounds(40, 300, w - 80, 50);
                }
                revalidate();
                repaint();
            }
        });
    }
    
    private void initSearchUI() {
        // Title
        JLabel title = new JLabel("Search Events");
        title.setFont(new Font("Arial", Font.PLAIN, 42));
        title.setForeground(Color.WHITE);
        title.setBounds(40, 30, 300, 50);
        add(title);
        
        // Search Field
        searchField = new JTextField();
        searchField.setBackground(Color.WHITE);
        searchField.setFont(new Font("Arial", Font.PLAIN, 16));
        searchField.setForeground(Color.BLACK);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));
        searchField.setBounds(40, 110, 860, 55);
        add(searchField);

        // Add a hint label that appears when field is empty
        JLabel hintLabel = new JLabel("Search by event name or venue...");
        hintLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        hintLabel.setForeground(Color.GRAY);
        hintLabel.setBounds(55, 128, 300, 25);
        add(hintLabel);
        
        // Show/hide hint label based on focus
        searchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                hintLabel.setVisible(false);
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    hintLabel.setVisible(true);
                }
            }
        });
        
        // Filter ComboBox
        String[] filters = {"All Events", "Upcoming Events"};
        filterCombo = new JComboBox<>(filters);
        filterCombo.setBackground(Color.WHITE);
        filterCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        filterCombo.setBounds(40, 175, 200, 35);
        add(filterCombo);
        
        // Search button
        RoundedButton searchBtn = new RoundedButton("Search");
        searchBtn.setBounds(250, 175, 100, 35);
        searchBtn.setNormalBgColor(new Color(52, 152, 219));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setSelectedBgColor(new Color(41, 128, 185));
        searchBtn.setFocusPainted(false);
        searchBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        add(searchBtn);

        // Loading Label
        loadingLabel = new JLabel("Loading events...", SwingConstants.CENTER);
        loadingLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        loadingLabel.setForeground(Color.LIGHT_GRAY);
        loadingLabel.setVisible(false);
        add(loadingLabel);
        
        // No Results Label
        noResultsLabel = new JLabel("No events found. Try a different search term!");
        noResultsLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        noResultsLabel.setForeground(Color.LIGHT_GRAY);
        noResultsLabel.setHorizontalAlignment(SwingConstants.CENTER);
        noResultsLabel.setVisible(false);
        add(noResultsLabel);
        
        // Results Panel
        resultsPanel = new JPanel();
        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));
        resultsPanel.setBackground(new Color(35, 35, 35));
        
        scrollPane = new JScrollPane(resultsPanel);
        scrollPane.setBounds(40, 230, 880, 550);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(new Color(35, 35, 35));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane);
        
        // Event listeners
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                performSearch();
            }
        });
        
        filterCombo.addActionListener(e -> performSearch());
        searchBtn.addActionListener(e -> performSearch());
        
        SwingUtilities.invokeLater(() -> performSearch());
    }
    
    private void performSearch() {
        String rawText = searchField.getText();
        String query = rawText.trim().toLowerCase();
        boolean isSearchEmpty = query.isEmpty() || 
                           rawText.equals("Search by event name or venue...") ||
                           rawText.equals("Search Event...");

        String filter = (String) filterCombo.getSelectedItem(); 
        // Show loading
        loadingLabel.setVisible(true);
        scrollPane.setVisible(false);
        noResultsLabel.setVisible(false);
        
        // Use SwingWorker to load events in background
        SwingWorker<List<Event>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Event> doInBackground() {
                // Try to get all events first, then filter
                List<Event> allEvents = eventService.getPublishedEvents();
            
                System.out.println("Published events count: " + (allEvents != null ? allEvents.size() : 0));
                return allEvents;
            }
            
            @Override
            protected void done() {
                try {
                    List<Event> allEvents = get();
                    loadingLabel.setVisible(false);
                    
                    if (allEvents == null || allEvents.isEmpty()) {
                        showNoResults("No events available at the moment.\nPlease check if events have been created and published.");
                        return;
                    }
                    
                    // Filter events based on search and filter
                    List<Event> filteredEvents = new java.util.ArrayList<>();
                    for (Event event : allEvents) {
                        boolean includeEvent = false;
                    
                        if (isSearchEmpty) {
                            // Show ALL events when search is empty
                            includeEvent = true;
                        } else {
                            // Only show events that match the search
                            String eventName = event.getEventName() != null ? event.getEventName().toLowerCase() : "";
                            String venue = event.getEventVenue() != null ? event.getEventVenue().toLowerCase() : "";
                            includeEvent = eventName.contains(query) || venue.contains(query);
                        }
                        
                        // Apply filter
                        if (includeEvent && applyFilter(event, filter)) {
                            filteredEvents.add(event);
                        }
                    }
                    
                    System.out.println("Filtered events count: " + filteredEvents.size());
                    
                    if (filteredEvents.isEmpty()) {
                        if (isSearchEmpty) {
                            showNoResults("No events available.");
                        } else {
                            showNoResults("No events match '" + query + "'");
                        }
                        return;
                    }
                    
                    displayResults(filteredEvents);
                    
                } catch (Exception ex) {
                    ex.printStackTrace();
                    loadingLabel.setVisible(false);
                    showNoResults("Error loading events: " + ex.getMessage());
                }
            }
        };
        
        worker.execute();
    }

    private boolean applyFilter(Event event, String filter) {
        if (filter.equals("All Events")) {
            return true;
        }
        
        if (filter.equals("Upcoming Events")) {
            LocalDateTime now = LocalDateTime.now();
            boolean isUpcoming = event.getStartDateTime().isAfter(now);
            return isUpcoming;
        }
        
        return true;
    }

    private boolean matchesSearch(Event event, String query) {
        return true;
    }

    private boolean matchesFilter(Event event, String filter) {
        return true;
    }
    
    private void displayResults(List<Event> events) {
        resultsPanel.removeAll();
        noResultsLabel.setVisible(false);
        scrollPane.setVisible(true);
        
        for (Event event : events) {
            resultsPanel.add(createEventCard(event));
            resultsPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        }
        
        resultsPanel.revalidate();
        resultsPanel.repaint();

        System.out.println("Displayed " + events.size() + " events");
    }
    
    private void showNoResults(String message) {
        resultsPanel.removeAll();
        noResultsLabel.setText("<html><div style='text-align: center;'>" + message + "</div></html>");
        noResultsLabel.setVisible(true);
        scrollPane.setVisible(false);
        resultsPanel.revalidate();
        resultsPanel.repaint();
    }
    
    private JPanel createEventCard(Event event) {
        JPanel card = new JPanel(null);
        card.setMaximumSize(new Dimension(2000, 200));
        card.setPreferredSize(new Dimension(880, 200));
        card.setBackground(new Color(45, 45, 45));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        boolean isSoldOut = eventService.isEventSoldOut(event.getEventId());
        
        // Image/Icon area with event-specific icon
        JPanel imgPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(60, 60, 60));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                
                // Draw event-specific emoji icon
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 50));
                g2.setColor(Color.WHITE);
                String icon = getEventIcon(event.getEventType().name());
                g2.drawString(icon, getWidth() / 2 - 25, getHeight() / 2 + 15);
            }
        };
        imgPanel.setBounds(10, 10, 180, 180);
        card.add(imgPanel);
        
        // Event details
        int x = 230;
        
        // Event Name
        JLabel nameLabel = new JLabel(event.getEventName());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 22));
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setBounds(x, 15, 600, 35);
        card.add(nameLabel);
        
        // Date
        JLabel dateLabel = new JLabel("📅 Date: " + event.getStartDate());
        dateLabel.setFont(new Font("Arial", Font.PLAIN, 15));
        dateLabel.setForeground(Color.LIGHT_GRAY);
        dateLabel.setBounds(x, 55, 500, 25);
        card.add(dateLabel);

        // Start Time and End Time
        JLabel timeLabel = new JLabel("⏰ Time: " + event.getStartTime() + " - " + event.getEndTime());
        timeLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        timeLabel.setForeground(Color.LIGHT_GRAY);
        timeLabel.setBounds(x, 85, 500, 25);
        card.add(timeLabel);
        
        // Location
        JLabel locationLabel = new JLabel("📍 Location: " + event.getEventVenue());
        locationLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        locationLabel.setForeground(Color.LIGHT_GRAY);
        locationLabel.setBounds(x, 115, 500, 25);
        card.add(locationLabel);
        
        // Price range (showing min - max price)
        String priceRange = getPriceRange(event);
        JLabel priceLabel = new JLabel("💰 Ticket Price: "  + priceRange);
        priceLabel.setFont(new Font("Arial", Font.BOLD, 15));
        priceLabel.setForeground(new Color(46, 204, 113));
        priceLabel.setBounds(x, 145, 300, 25);
        card.add(priceLabel);

        // ✅ Add sold-out badge if event is sold out
        if (isSoldOut) {
            JLabel soldOutLabel = new JLabel("SOLD OUT");
            soldOutLabel.setFont(new Font("Arial", Font.BOLD, 12));
            soldOutLabel.setForeground(Color.RED);
            soldOutLabel.setBounds(x + 450, 40, 120, 25);
            card.add(soldOutLabel);
        }

        // Status badge with color
        String status = event.getStatus();
        JLabel statusLabel;
        if (event.isCompleted()) {
            statusLabel = new JLabel("COMPLETED");
            statusLabel.setForeground(new Color(241, 196, 15)); // Yellow
        } else {
            statusLabel = new JLabel(status);
            statusLabel.setForeground(status.equals("PUBLISHED") ? new Color(46, 204, 113) : Color.ORANGE);
        }
        statusLabel.setFont(new Font("Arial", Font.BOLD, 12));
        statusLabel.setBounds(x + 450, 20, 100, 25);
        card.add(statusLabel);
        
        // View Details button
        RoundedButton viewBtn = new RoundedButton("View Details");
        viewBtn.setBounds(x + 450, 130, 130, 35);
        viewBtn.setBackground(new Color(52, 152, 219));
        viewBtn.setForeground(Color.WHITE);
        viewBtn.setFocusPainted(false);
        viewBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        viewBtn.addActionListener(e -> showEventDetails(event));
        card.add(viewBtn);
        
        return card;
    }

    // Helper method to get price range
    private String getPriceRange(Event event) {
        List<TicketClass> ticketClasses = eventService.getTicketClassesForEvent(event.getEventId());
        if (ticketClasses == null || ticketClasses.isEmpty()) {
            return "Price not available";
        }
        
        double minPrice = Double.MAX_VALUE;
        double maxPrice = Double.MIN_VALUE;
        
        for (TicketClass tc : ticketClasses) {
            double price = tc.getPrice();
            if (price < minPrice) minPrice = price;
            if (price > maxPrice) maxPrice = price;
        }
        
        if (minPrice == maxPrice) {
            return minPrice == 0 ? "FREE" : String.format("RM %.2f", minPrice);
        } else {
            return String.format("RM %.2f - RM %.2f", minPrice, maxPrice);
        }
    }

    // Helper method to get emoji icon based on event type
    private String getEventIcon(String eventType) {
        switch (eventType) {
            case "CONFERENCE":
                return "💼";
            case "CONCERT":
                return "🎸";
            case "WORKSHOP":
                return "💻";
            case "SEMINAR":
                return "📚";
            default:
                return "🎉";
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
    
    private void showEventDetails(Event event) {
        // Check if user is logged in and is an attendee
        User currentUser = mainFrame.getCurrentUser();
        boolean isAttendee = (currentUser instanceof Attendee);
        boolean isAlreadyRegistered = false;
        
        boolean isSoldOut = eventService.isEventSoldOut(event.getEventId());
        
        if (isAttendee) {
            int attendeeId = ((Attendee) currentUser).getAttendeeId();
            isAlreadyRegistered = eventService.isAttendeeRegistered(event.getEventId(), attendeeId);
        }
        
        // Create custom dialog
        JDialog detailsDialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Event Details", Dialog.ModalityType.APPLICATION_MODAL);
        detailsDialog.setSize(500, 550);
        detailsDialog.setLocationRelativeTo(this);
        detailsDialog.setLayout(new BorderLayout());
        detailsDialog.getContentPane().setBackground(new Color(35, 35, 35));
        
        // Create content panel
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(new Color(35, 35, 35));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Top Section with Availability
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(new Color(35, 35, 35));
        topPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Event Name
        JLabel nameLabel = new JLabel(event.getEventName());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 24));
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(nameLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // ===== TICKET AVAILABILITY SECTION AT TOP CENTER =====
        JPanel availabilityHeaderPanel = new JPanel();
        availabilityHeaderPanel.setLayout(new BoxLayout(availabilityHeaderPanel, BoxLayout.Y_AXIS));
        availabilityHeaderPanel.setBackground(new Color(45, 45, 45));
        availabilityHeaderPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 60)),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        availabilityHeaderPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        availabilityHeaderPanel.setMaximumSize(new Dimension(450, 120));
        
        JLabel availTitleLabel = new JLabel("🎟️ TICKET AVAILABILITY");
        availTitleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        availTitleLabel.setForeground(DesignColour.HEADER_GRAY);
        availTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        availabilityHeaderPanel.add(availTitleLabel);
        availabilityHeaderPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        // Get ticket availability summary
        List<TicketClass> ticketClasses = eventService.getTicketClassesForEvent(event.getEventId());
        
        // Create a panel for the ticket types (VIP, Early Bird, Standard)
        JPanel ticketTypesPanel = new JPanel();
        ticketTypesPanel.setLayout(new BoxLayout(ticketTypesPanel, BoxLayout.Y_AXIS));
        ticketTypesPanel.setBackground(new Color(45, 45, 45));
        ticketTypesPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        for (TicketClass tc : ticketClasses) {
            JPanel ticketRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
            ticketRow.setBackground(new Color(45, 45, 45));
            
            // Ticket type name with color
            JLabel typeLabel = new JLabel(tc.getType().getDisplayName());
            typeLabel.setFont(new Font("Arial", Font.BOLD, 13));
            
            // Set color based on ticket type
            switch (tc.getType()) {
                case VIP:
                    typeLabel.setForeground(new Color(255, 215, 0)); // Gold
                    break;
                case EARLY_BIRD:
                    typeLabel.setForeground(new Color(135, 206, 235)); // Sky blue
                    break;
                default:
                    typeLabel.setForeground(new Color(152, 251, 152)); // Pale green
            }
            ticketRow.add(typeLabel);
            
            // Price
            JLabel priceLabel = new JLabel(String.format("RM %.2f", tc.getPrice()));
            priceLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            priceLabel.setForeground(Color.WHITE);
            ticketRow.add(priceLabel);
            
            // Availability
            int available = tc.getAvailableCount();
            String availText = available + " left";
            JLabel availLabel = new JLabel(availText);
            availLabel.setFont(new Font("Arial", Font.BOLD, 12));
            if (available == 0) {
                availLabel.setForeground(Color.RED);
            } else if (available < 10) {
                availLabel.setForeground(new Color(255, 165, 0)); // Orange
            } else {
                availLabel.setForeground(new Color(46, 204, 113)); // Green
            }
            ticketRow.add(availLabel);
            
            ticketTypesPanel.add(ticketRow);
        }
        
        availabilityHeaderPanel.add(ticketTypesPanel);
        contentPanel.add(availabilityHeaderPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        if (isSoldOut) {
            JLabel soldOutWarning = new JLabel("⚠️ SOLD OUT - No tickets available ⚠️");
            soldOutWarning.setFont(new Font("Arial", Font.BOLD, 14));
            soldOutWarning.setForeground(Color.RED);
            soldOutWarning.setAlignmentX(Component.CENTER_ALIGNMENT);
            topPanel.add(soldOutWarning);
        }
        topPanel.add(Box.createRigidArea(new Dimension(0, 15)));
                
        // Event details panel
        JPanel detailsPanel = new JPanel(new GridBagLayout());
        detailsPanel.setBackground(new Color(35, 35, 35));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        addDetailRow(detailsPanel, "📅 Date:", event.getStartDate() + " at " + event.getStartTime(), gbc);
        addDetailRow(detailsPanel, "⏰ Ends:", event.getEndDate() + " at " + event.getEndTime(), gbc);
        addDetailRow(detailsPanel, "📍 Location:", event.getEventVenue(), gbc);
        addDetailRow(detailsPanel, "👥 Capacity:", String.valueOf(event.getEventCapacity()), gbc);
        addDetailRow(detailsPanel, "🎟️ Price:", getPriceRange(event), gbc);
        addDetailRow(detailsPanel, "📌 Status:", event.getStatus(), gbc);
        
        if (event.getEventDescription() != null && !event.getEventDescription().isEmpty()) {
            addDetailRow(detailsPanel, "📝 Description:", event.getEventDescription(), gbc);
        }
        
        contentPanel.add(detailsPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(new Color(35, 35, 35));
        
        // Close button
        RoundedButton closeBtn = new RoundedButton("Close");
        closeBtn.setNormalBgColor(new Color(149, 165, 166));
        closeBtn.setPreferredSize(new Dimension(120, 40));
        closeBtn.addActionListener(e -> detailsDialog.dispose());
        buttonPanel.add(closeBtn);
        
        // Show different button based on registration status
        if (isAttendee) {
            if (isAlreadyRegistered) {
                // Already registered - show "Already Registered" disabled button
                RoundedButton registeredBtn = new RoundedButton("Already Registered");
                registeredBtn.setNormalBgColor(new Color(149, 165, 166));
                registeredBtn.setPreferredSize(new Dimension(160, 40));
                registeredBtn.setEnabled(false);
                buttonPanel.add(registeredBtn);
            } else if (isSoldOut) {
                RoundedButton soldOutBtn = new RoundedButton("Sold Out");
                soldOutBtn.setNormalBgColor(new Color(149, 165, 166));
                soldOutBtn.setPreferredSize(new Dimension(160, 40));
                soldOutBtn.setEnabled(false);
                soldOutBtn.setToolTipText("This event is sold out");
                buttonPanel.add(soldOutBtn);
            } else {
                // Not registered - show "Register Now" button
                RoundedButton registerBtn = new RoundedButton("Register Now");
                registerBtn.setNormalBgColor(new Color(46, 204, 113));
                registerBtn.setSelectedBgColor(new Color(39, 174, 96));
                registerBtn.setPreferredSize(new Dimension(160, 40));
                registerBtn.addActionListener(e -> {
                    detailsDialog.dispose();
                    EventRegistrationDialog dialog = new EventRegistrationDialog(mainFrame, event);
                    dialog.setVisible(true);
                });
                buttonPanel.add(registerBtn);
            }
        }
        
        contentPanel.add(buttonPanel);
        
        // Make scrollable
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
        performSearch();
    }
}