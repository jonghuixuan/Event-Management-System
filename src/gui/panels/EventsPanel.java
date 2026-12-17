package gui.panels;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.*;

import enums.Enums.EventType;
import gui.MainFrame;
import gui.components.*;
import service.EventManagementService;
import service.UserManager;
import model.Event;
import model.Session;
import model.TicketClass;

public class EventsPanel extends JPanel {

    private MainFrame mainFrame;
    private JPanel listWrapper; 
    private EventManagementService eventService;
    private UserManager userManager;
    private Object status;
    private JComboBox<String> filterCombo;
    private List<Event> allEvents;

    public EventsPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.eventService = mainFrame.getEventService();
        this.userManager = mainFrame.getUserManager();

        setLayout(new BorderLayout());
        setBackground(DesignColour.BG_DARK);  

        createHeader();
        createEventList();  
    }

    public void refreshEvents(){
        System.out.println("Refreshing EventsPanel...");
        // Clear existing events
        listWrapper.removeAll();
        // Reload events from service (which reads from file)
        loadEventsFromFile();
        applyFilter();
        // Refresh the display
        listWrapper.revalidate();
        listWrapper.repaint();
    }

    private void createHeader(){
        JPanel header = new JPanel(new GridLayout(3, 1));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(30, 40, 20, 40));

        JLabel title = new JLabel("Event Management");
        title.setFont(new Font("Arial", Font.PLAIN, 36));
        title.setForeground(Color.WHITE);
        
        JLabel subtitle = new JLabel("Organization Events");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 24));
        subtitle.setForeground(Color.WHITE);

        // Filter panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterPanel.setOpaque(false);
        filterPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel filterLabel = new JLabel("Filter by Status:");
        filterLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        filterLabel.setForeground(Color.WHITE);
        filterPanel.add(filterLabel);
        
        String[] filterOptions = {"All Events", "Published Only", "Completed Only"};
        filterCombo = new JComboBox<>(filterOptions);
        filterCombo.setBackground(Color.WHITE);
        filterCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        filterCombo.setPreferredSize(new Dimension(150, 35));
        filterCombo.addActionListener(e -> applyFilter());
        filterPanel.add(filterCombo);
        
        // Refresh button
        RoundedButton refreshBtn = new RoundedButton("Refresh");
        refreshBtn.setNormalBgColor(new Color(52, 152, 219));
        refreshBtn.setPreferredSize(new Dimension(100, 35));
        refreshBtn.addActionListener(e -> refreshEvents());
        filterPanel.add(refreshBtn);
        
        header.add(title);
        header.add(Box.createRigidArea(new Dimension(0, 10)));
        header.add(subtitle);
        header.add(Box.createRigidArea(new Dimension(0, 15)));
        header.add(filterPanel);
        
        add(header, BorderLayout.NORTH);
    }

    private void applyFilter(){
        if(allEvents == null){
            return;
        }
        String selectedFilter = (String) filterCombo.getSelectedItem();
        List<Event> filteredEvents;
        
        if (selectedFilter.equals("All Events")) {
            filteredEvents = allEvents;
        } else if (selectedFilter.equals("Published Only")) {
            filteredEvents = allEvents.stream()
                .filter(e -> "PUBLISHED".equals(e.getStatus()))
                .collect(Collectors.toList());
        } else { // Completed Only
            filteredEvents = allEvents.stream()
                .filter(e -> "COMPLETED".equals(e.getStatus()))
                .collect(Collectors.toList());
        }
        
        displayEvents(filteredEvents);
    }

    private void displayEvents(List<Event> events) {
        listWrapper.removeAll();
        
        if (events.isEmpty()) {
            JLabel noEvents = new JLabel("No events found.");
            noEvents.setForeground(DesignColour.TEXT_WHITE);
            noEvents.setFont(new Font("Arial", Font.PLAIN, 18));
            noEvents.setAlignmentX(Component.CENTER_ALIGNMENT);
            listWrapper.add(noEvents);
        } else {
            for (Event event : events) {
                addEventToList(event);
            }
        }
        
        listWrapper.revalidate();
        listWrapper.repaint();
    }
        
    private void createEventList(){
        listWrapper = new JPanel();
        listWrapper.setLayout(new BoxLayout(listWrapper, BoxLayout.Y_AXIS));
        listWrapper.setOpaque(false);

        JPanel cardCenteringPanel = new JPanel(new GridBagLayout());
        cardCenteringPanel.setOpaque(false);
        cardCenteringPanel.add(listWrapper);

        // Load all events initially
        loadEventsFromFile();
        applyFilter();

        JScrollPane scrollPane = new JScrollPane(cardCenteringPanel);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadEventsFromFile(){
        // Load all events from service
        allEvents = eventService.getAllEventsForOrganizer();
        
        // Refresh ticket classes for each event
        for (Event event : allEvents) {
            List<TicketClass> freshClasses = eventService.getTicketClassesForEvent(event.getEventId());
            event.setTicketClasses(freshClasses);
        }
        
        System.out.println("=== EVENTS PANEL ===");
        System.out.println("Number of events found: " + allEvents.size());
    }

    private void addEventToList(Event event) {
        JPanel card = createFunctionalEventCard(event);
        listWrapper.add(card);
        listWrapper.add(Box.createRigidArea(new Dimension(0,15)));
    }

    private JPanel createFunctionalEventCard(Event event) {
        JPanel card = new JPanel(null); 
        card.setPreferredSize(new Dimension(800, 280));
        card.setMinimumSize(new Dimension(800, 280));
        card.setMaximumSize(new Dimension(800, 280));
        card.setBackground(new Color(45, 45, 45)); 
        card.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 60), 1));

        // Image placeholder
        JPanel imgBox = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(60, 60, 60));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                
                // Draw event-specific emoji icon
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 60));
                g2.setColor(Color.WHITE);
                String icon = getEventIcon(event.getEventType().name());
                g2.drawString(icon, getWidth() / 2 - 30, getHeight() / 2 + 20);
            }
        };
        imgBox.setBounds(20, 20, 250, 200);
        card.add(imgBox);
        
        // Event name
        JLabel nameLbl = new JLabel(event.getEventName());
        nameLbl.setFont(new Font("Arial", Font.BOLD, 22));
        nameLbl.setForeground(Color.WHITE);
        nameLbl.setBounds(290, 30, 400, 30);
        card.add(nameLbl);
        
        // Date
        JLabel dateLbl = new JLabel("Date: " + event.getStartDate());
        dateLbl.setFont(new Font("Arial", Font.PLAIN, 16));
        dateLbl.setForeground(Color.WHITE);
        dateLbl.setBounds(290, 70, 400, 25);
        card.add(dateLbl);
        
        // Time
        JLabel timeLbl = new JLabel("Time: " + event.getStartTime() + " to " + event.getEndTime());
        timeLbl.setFont(new Font("Arial", Font.PLAIN, 16));
        timeLbl.setForeground(Color.WHITE);
        timeLbl.setBounds(290, 105, 400, 25);
        card.add(timeLbl);
        
        // Location
        JLabel locLbl = new JLabel("Location: " + event.getEventVenue());
        locLbl.setFont(new Font("Arial", Font.PLAIN, 16));
        locLbl.setForeground(Color.WHITE);
        locLbl.setBounds(290, 140, 400, 25);
        card.add(locLbl);
        
        // Tickets available
        int ticketsAvailable = event.getTicketsAvailable();
        JLabel ticketsLbl = new JLabel("Tickets: " + ticketsAvailable + " available");
        ticketsLbl.setFont(new Font("Arial", Font.PLAIN, 16));
        ticketsLbl.setForeground(Color.WHITE);
        ticketsLbl.setBounds(290, 175, 400, 25);
        card.add(ticketsLbl);
        
        // Status Badge
        String status = event.getStatus();
        if (status == null) {
            status = "PUBLISHED";
        }
        
        JLabel statusLabel = new JLabel(status);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 12));
        if (status.equals("PUBLISHED")) {
            statusLabel.setForeground(new Color(46, 204, 113)); // Green
        } else if (status.equals("COMPLETED")) {
            statusLabel.setForeground(new Color(241, 196, 15)); // Yellow
        } else {
            statusLabel.setForeground(Color.ORANGE);
        }
        statusLabel.setBounds(650, 30, 100, 25);
        card.add(statusLabel);
        
        // Check if event is today and not completed - use status check
        boolean isToday = event.getStartDateTime().toLocalDate().equals(java.time.LocalDate.now());
        boolean isCompleted = status.equals("COMPLETED");

        // Check if all sessions are completed (for conferences)
        boolean allSessionsCompleted = event.areAllSessionsCompleted();
        String disableReason = "";

         if (event.getEventType() == EventType.CONFERENCE && !allSessionsCompleted && !isCompleted) {
            disableReason = "Cannot complete: Not all sessions have ended";
        }
        
        // Attendance Code (only show if event is today, not completed, and published)
        if (isToday && !isCompleted && status.equals("PUBLISHED")) {
            String attendanceCode = event.getAttendanceCode();
            if (attendanceCode == null || attendanceCode.isEmpty()) {
                attendanceCode = event.generateAttendanceCode();
                eventService.updateEvent(event);
            }
            
            JLabel codeLabel = new JLabel("📋 Attendance Code: " + attendanceCode);
            codeLabel.setFont(new Font("Arial", Font.BOLD, 16));
            codeLabel.setForeground(new Color(255, 215, 0));
            codeLabel.setBounds(290, 210, 300, 25);
            card.add(codeLabel);
            
            // Mark as Completed button
            RoundedButton completeBtn = new RoundedButton("Mark as Completed");
            completeBtn.setBounds(570, 225, 180, 35);
            completeBtn.setNormalBgColor(new Color(241, 196, 15));
            completeBtn.setNormalTextColor(Color.BLACK);

            if (event.getEventType() == EventType.CONFERENCE && !allSessionsCompleted) {
                completeBtn.setEnabled(false);
                completeBtn.setToolTipText(disableReason);
            }
                
            // Use a final reference to event for the lambda
            final Event currentEvent = event;
            completeBtn.addActionListener(e -> markEventAsCompleted(currentEvent, card));
            card.add(completeBtn);
        }
        
        // Delete button
        JLabel deleteBtn = new JLabel("✕");
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setFont(new Font("Arial", Font.BOLD, 20));
        deleteBtn.setBounds(750, 20, 30, 30);
        deleteBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        deleteBtn.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { 
                showDeletePopUp(card, event); 
            }
        });
        card.add(deleteBtn);
        
        // Edit button
        JLabel editBtn = new JLabel("<html><u>Edit</u></html>");
        editBtn.setForeground(Color.WHITE);
        editBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        editBtn.setBounds(670, 175, 40, 25);
        editBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        // Disable edit for completed events
        if (event.isCompleted() || "COMPLETED".equals(event.getStatus())) {
            editBtn.setEnabled(false);
            editBtn.setForeground(Color.GRAY);
            editBtn.setToolTipText("Cannot edit completed events");
        } else {
            editBtn.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) { 
                    showEditPopUp(event); 
                }
            });
        }
        card.add(editBtn);
        
        // View Sessions button for conferences
        if(event.getEventType() == EventType.CONFERENCE){
            JLabel sessionBtn = new JLabel("<html><u>View Sessions</u></html>");
            sessionBtn.setForeground(Color.WHITE);
            sessionBtn.setFont(new Font("Arial", Font.PLAIN, 14));
            sessionBtn.setBounds(290, 240, 120, 25);
            sessionBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            sessionBtn.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    showSessionsDialog(event);
                }
            });
            card.add(sessionBtn);
        }
        
        return card;
    }

    // Helper method 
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

    private void markEventAsCompleted(Event event, JPanel card) {
        if (event.getEventType() == EventType.CONFERENCE) {
            List<Session> sessions = eventService.getSessionsForEvent(event.getEventId());
            LocalDateTime now = LocalDateTime.now();
            
            // Check if any session is still ongoing or future
            boolean hasActiveSessions = sessions.stream()
                .anyMatch(s -> s.getEndTime().isAfter(now));
            
            if (hasActiveSessions) {
                JOptionPane.showMessageDialog(this,
                    "Cannot mark event as completed because it still has active or future sessions!\n" +
                    "Please wait until all sessions are finished.",
                    "Cannot Complete Event",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Mark '" + event.getEventName() + "' as completed?\n\n" +
            "This will:\n" +
            "• End the event\n" +
            "• Speakers can no longer sign in\n" +
            "• Attendees can no longer register\n" +
            "• Event will show as COMPLETED",
            "Confirm Completion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            // Update the event status
            event.setCompleted(true);
            event.setStatus("COMPLETED");
            
            // Save to service
            eventService.updateEvent(event);
            
            // Refresh the entire panel to show updated status
            refreshEvents();
            
            JOptionPane.showMessageDialog(this,
                "Event marked as COMPLETED!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showDeletePopUp(JPanel cardToRemove, Event event) {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete '" + event.getEventName() + "'?",
            "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            eventService.deleteEvent(event.getEventId());
            listWrapper.remove(cardToRemove);
            listWrapper.revalidate();
            listWrapper.repaint();
            JOptionPane.showMessageDialog(this, "Event deleted successfully!");
        }
    }

    private void showEditPopUp(Event event) {
        AddEventPanel editPanel = new AddEventPanel(mainFrame, event);
        mainFrame.getMainContentPanel().add(editPanel, MainFrame.EDIT_EVENT_PANEL);
        mainFrame.showPanel(MainFrame.EDIT_EVENT_PANEL);
        mainFrame.setTitle("Edit Event - " + event.getEventName());
    }

    private void showSessionsDialog(Event event) {
        JDialog sessionsDialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Sessions - " + event.getEventName());
        sessionsDialog.setSize(600, 500);
        sessionsDialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(DesignColour.BG_DARK);
        
        JLabel header = new JLabel("Conference Sessions", SwingConstants.CENTER);
        header.setFont(new Font("Arial", Font.BOLD, 20));
        header.setForeground(DesignColour.TEXT_WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        mainPanel.add(header, BorderLayout.NORTH);
        
        List<Session> sessions = eventService.getSessionsForEvent(event.getEventId());
        JPanel sessionsListPanel = new JPanel();
        sessionsListPanel.setLayout(new BoxLayout(sessionsListPanel, BoxLayout.Y_AXIS));
        sessionsListPanel.setBackground(DesignColour.BG_DARK);
        
        if (sessions.isEmpty()) {
            JLabel noSessions = new JLabel("No sessions scheduled for this conference.");
            noSessions.setForeground(DesignColour.TEXT_WHITE);
            noSessions.setAlignmentX(Component.CENTER_ALIGNMENT);
            sessionsListPanel.add(noSessions);
        } else {
            for (Session session : sessions) {
                sessionsListPanel.add(createSessionCard(session));
                sessionsListPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }
        
        JScrollPane scrollPane = new JScrollPane(sessionsListPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> sessionsDialog.dispose());
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(DesignColour.BG_DARK);
        buttonPanel.add(closeBtn);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        sessionsDialog.add(mainPanel);
        sessionsDialog.setVisible(true);
    }

    private JPanel createSessionCard(Session session) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(45, 45, 45));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 60)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        card.setMaximumSize(new Dimension(2000, 170));
        
        // Left panel - Image placeholder
        JPanel imagePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(60, 60, 60));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 35));
                g2.setColor(Color.WHITE);
                g2.drawString("🎤", getWidth() / 2 - 18, getHeight() / 2 + 12);
            }
        };
        imagePanel.setPreferredSize(new Dimension(200, 140));
        imagePanel.setBackground(new Color(45, 45, 45));
        card.add(imagePanel, BorderLayout.WEST);
        
        // Center panel - session info
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBackground(new Color(45, 45, 45));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(3, 10, 3, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        // Session Title
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel titleLabel = new JLabel(session.getTitle());
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(new Color(52, 152, 219));
        infoPanel.add(titleLabel, gbc);
        
        // Date and Time
        gbc.gridy = 1;
        JLabel dateTimeLabel = new JLabel("📅 " + session.getStartTime().toLocalDate() + 
                                        "  |  ⏰ " + session.getStartTime().toLocalTime() + 
                                        " - " + session.getEndTime().toLocalTime());
        dateTimeLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        dateTimeLabel.setForeground(Color.LIGHT_GRAY);
        infoPanel.add(dateTimeLabel, gbc);
        
        // Room
        gbc.gridy = 2;
        JLabel roomLabel = new JLabel("📍 Room / Hall: " + session.getRoom());
        roomLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        roomLabel.setForeground(Color.LIGHT_GRAY);
        infoPanel.add(roomLabel, gbc);
        
        // Capacity
        gbc.gridy = 3;
        JLabel capacityLabel = new JLabel("👥 Capacity: " + session.getCapacity() + 
                                        "  |  Registered: " + session.getRegisteredCount());
        capacityLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        capacityLabel.setForeground(new Color(46, 204, 113));
        infoPanel.add(capacityLabel, gbc);
        
        card.add(infoPanel, BorderLayout.CENTER);
        
        
        // Add hover effect
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                card.setBackground(new Color(55, 55, 55));
                imagePanel.setBackground(new Color(55, 55, 55));
                infoPanel.setBackground(new Color(55, 55, 55));
                imagePanel.repaint();
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                card.setBackground(new Color(45, 45, 45));
                imagePanel.setBackground(new Color(45, 45, 45));
                infoPanel.setBackground(new Color(45, 45, 45));
                imagePanel.repaint();
            }
        });
        
        return card;
    }
    
    private ImageIcon createStatusIcon(Color color) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(0, 0, 10, 10);
            }
        };
        panel.setPreferredSize(new Dimension(10, 10));
        panel.setBackground(new Color(45, 45, 45));
        
        BufferedImage image = new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB);
        panel.paint(image.getGraphics());
        return new ImageIcon(image);
    }
    
    public void refreshData() {
        refreshEvents();
    }
}