package gui.panels;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;

import enums.Enums.SessionStatus;
import gui.MainFrame;
import gui.components.DesignColour;
import gui.components.RoundedButton;
import model.Event;
import model.Session;
import model.Speaker;
import model.User;
import service.EventManagementService;

public class SpeakerSessionsPanel extends JPanel {
    
    private MainFrame mainFrame;
    private EventManagementService eventService;
    private User currentUser;
    
    // Components
    private JPanel sessionsPanel;
    private JScrollPane scrollPane;
    private JLabel noSessionsLabel;
    private JLabel loadingLabel;
    private JComboBox<String> filterCombo;
    private List<Session> allSessions;
    private List<Event> speakerEvents;
    
    public SpeakerSessionsPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.eventService = mainFrame.getEventService();

        this.allSessions = new ArrayList<>();
        this.speakerEvents = new ArrayList<>();
        
        setLayout(new BorderLayout());
        setBackground(DesignColour.BG_DARK);
        
        initUI();
        loadMySessions();
    }
    
    private void initUI() {
        // Main panel with GridBagLayout like OrganizerPanel
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(DesignColour.BG_DARK);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        
        // Welcome message
        JLabel welcomeTxt = new JLabel("MY SESSIONS");
        welcomeTxt.setForeground(DesignColour.TEXT_WHITE);
        welcomeTxt.setFont(new Font("Arial", Font.BOLD, 36));
        welcomeTxt.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.add(welcomeTxt, gbc);
        
        gbc.gridy = 1;
        gbc.insets = new Insets(10, 20, 20, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Filter panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        filterPanel.setBackground(DesignColour.BG_DARK);
        
        JLabel filterLabel = new JLabel("Filter by Event:");
        filterLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        filterLabel.setForeground(Color.WHITE);
        filterPanel.add(filterLabel);
        
        String[] filterOptions = {"All Sessions", "Upcoming Sessions", "Completed Sessions"};
        filterCombo = new JComboBox<>(filterOptions);
        filterCombo.setBackground(Color.WHITE);
        filterCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        filterCombo.setPreferredSize(new Dimension(200, 35));
        filterCombo.addActionListener(e -> filterSessions());
        filterPanel.add(filterCombo);
        
        RoundedButton refreshBtn = new RoundedButton("Refresh");
        refreshBtn.setNormalBgColor(new Color(52, 152, 219));
        refreshBtn.setPreferredSize(new Dimension(120, 35));
        refreshBtn.addActionListener(e -> loadMySessions());
        filterPanel.add(refreshBtn);
        
        mainPanel.add(filterPanel, gbc);
        
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        
        // Create a panel to hold the sessions
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(DesignColour.BG_DARK);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 40, 20, 40));
        
        // Loading label
        loadingLabel = new JLabel("Loading your sessions...", SwingConstants.CENTER);
        loadingLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        loadingLabel.setForeground(Color.LIGHT_GRAY);
        loadingLabel.setVisible(false);
        
        // No sessions label
        noSessionsLabel = new JLabel("No sessions assigned yet.", SwingConstants.CENTER);
        noSessionsLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        noSessionsLabel.setForeground(Color.LIGHT_GRAY);
        noSessionsLabel.setVisible(false);
        
        // Sessions panel
        sessionsPanel = new JPanel();
        sessionsPanel.setLayout(new BoxLayout(sessionsPanel, BoxLayout.Y_AXIS));
        sessionsPanel.setBackground(DesignColour.BG_DARK);
        
        scrollPane = new JScrollPane(sessionsPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(DesignColour.BG_DARK);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        contentPanel.add(loadingLabel, BorderLayout.NORTH);
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.add(noSessionsLabel, BorderLayout.SOUTH);
        
        mainPanel.add(contentPanel, gbc);
        
        // Wrap in scroll pane for the entire content
        JScrollPane mainScrollPane = new JScrollPane(mainPanel);
        mainScrollPane.setBorder(null);
        mainScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        mainScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        
        add(mainScrollPane, BorderLayout.CENTER);
    }
    
    private void loadMySessions() {
        currentUser = mainFrame.getCurrentUser();

        if (currentUser == null || !(currentUser instanceof Speaker)) {
            showNoSessionsMessage("Please login as a speaker to view your sessions.");
            return;
        }
        
        loadingLabel.setVisible(true);
        scrollPane.setVisible(false);
        noSessionsLabel.setVisible(false);
        
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                int speakerId = ((Speaker) currentUser).getSpeakerId();
                
                // Get all sessions for this speaker
                List<Session> sessions = eventService.getSessionsForSpeaker(speakerId);
                allSessions = sessions != null ? sessions : new ArrayList<>();
                
                // Get all events for this speaker
                List<Event> events = eventService.getEventsBySpeaker(speakerId);
                speakerEvents = events != null ? events : new ArrayList<>();
                
                return null;
            }
            
            @Override
            protected void done() {
                loadingLabel.setVisible(false);
                // Apply current filter after loading new data
                applyCurrentFilter();
            }
        };
        
        worker.execute();
    }

    private void applyCurrentFilter() {
        String selectedFilter = (String) filterCombo.getSelectedItem();
    
        if (selectedFilter == null || selectedFilter.equals("All Sessions")) {
            displaySessions(allSessions);
        } else if (selectedFilter.equals("Upcoming Sessions")) {
            // Show sessions from events that are NOT completed AND session has not ended yet
            LocalDateTime now = LocalDateTime.now();
            List<Session> upcomingSessions = new ArrayList<>();
            
            for (Session session : allSessions) {
                // Get the event for this session
                Event event = findEventById(session.getEventId());
                boolean isEventCompleted = event != null && "COMPLETED".equals(event.getStatus());
                
                // Check if session has not ended yet (includes future AND ongoing)
                boolean sessionNotEnded = session.getEndTime().isAfter(now);
                
                // Debug output
                System.out.println("Session: " + session.getTitle() + 
                                ", Start: " + session.getStartTime() +
                                ", End: " + session.getEndTime() +
                                ", Event Completed: " + isEventCompleted +
                                ", Session Not Ended: " + sessionNotEnded);
                
                // Only add if event is NOT completed AND session has not ended
                if (!isEventCompleted && sessionNotEnded) {
                    upcomingSessions.add(session);
                    System.out.println("  -> ADDED to upcoming");
                }
            }
            System.out.println("Total upcoming sessions: " + upcomingSessions.size());
            displaySessions(upcomingSessions);
        } else if (selectedFilter.equals("Completed Sessions")) {
            // ONLY show sessions from events that ARE completed
            List<Session> completedSessions = new ArrayList<>();
            
            for (Session session : allSessions) {
                // Check if the associated event is completed
                Event event = findEventById(session.getEventId());
                boolean isEventCompleted = event != null && "COMPLETED".equals(event.getStatus());
                
                if (isEventCompleted) {
                    completedSessions.add(session);
                }
            }
            displaySessions(completedSessions);
        }
    }

    private void filterSessions() {
        applyCurrentFilter();
    }
    
    private Event findEventById(int eventId) {
        for (Event event : speakerEvents) {
            if (event.getEventId() == eventId) {
                return event;
            }
        }
        return null;
    }

    private void displaySessions(List<Session> sessions) {
        sessionsPanel.removeAll();

        if (sessions == null || sessions.isEmpty()) {
            String selectedFilter = (String) filterCombo.getSelectedItem();
            if ("Upcoming Sessions".equals(selectedFilter)) {
                showNoSessionsMessage("No upcoming sessions assigned to you.\nAll your sessions are in the past.");
            } else if ("Completed Sessions".equals(selectedFilter)) {
                showNoSessionsMessage("No completed sessions assigned to you.");
            } else {
                showNoSessionsMessage("No sessions assigned to you yet.");
            }
            return;
        }
        
        scrollPane.setVisible(true);
        noSessionsLabel.setVisible(false);
        
        // Group sessions by event - but only show events that have sessions in the filtered list
        // First, get unique event IDs from the filtered sessions
        java.util.Set<Integer> eventIdsInFilteredSessions = new java.util.HashSet<>();
        for (Session session : sessions) {
            eventIdsInFilteredSessions.add(session.getEventId());
        }
        
        // Now display only events that have sessions in the filtered list
        for (Event event : speakerEvents) {
            // Check if this event has any sessions in the filtered list
            if (eventIdsInFilteredSessions.contains(event.getEventId())) {
                // Get only the filtered sessions for this event
                List<Session> eventSessions = sessions.stream()
                    .filter(s -> s.getEventId() == event.getEventId())
                    .collect(Collectors.toList());
                
                if (!eventSessions.isEmpty()) {
                    // Add event header with color based on status
                    sessionsPanel.add(createEventHeader(event));
                    sessionsPanel.add(Box.createRigidArea(new Dimension(0, 15)));
                    
                    // Add sessions for this event
                    for (Session session : eventSessions) {
                        sessionsPanel.add(createSessionCard(session));
                        sessionsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
                    }
                    
                    sessionsPanel.add(Box.createRigidArea(new Dimension(0, 20)));
                }
            }
        }
        
        sessionsPanel.revalidate();
        sessionsPanel.repaint();
    }
    
    private JPanel createEventHeader(Event event) {
        JPanel header = new JPanel(new BorderLayout());
        
        // Get the current filter to determine color
        String selectedFilter = (String) filterCombo.getSelectedItem();
        
        Color headerColor;
        Color textColor;
        
        if ("Upcoming Sessions".equals(selectedFilter)) {
            // For upcoming events filter, always show blue
            headerColor = new Color(52, 152, 219); // Blue
            textColor = Color.WHITE;
        } else if ("Completed Sessions".equals(selectedFilter)) {
            // For completed events filter, always show yellow
            headerColor = new Color(255, 215, 0); // Yellow
            textColor = Color.WHITE;
        } else {
            // For all events, determine by actual event status
            String eventStatus = event.getStatus();
            if (eventStatus == null) eventStatus = "PUBLISHED";
            
            if (eventStatus.equals("COMPLETED")) {
                headerColor = new Color(255, 215, 0); // Yellow for completed
                textColor = Color.WHITE;
            } else {
                headerColor = new Color(52, 152, 219); // Blue for active
                textColor = Color.WHITE;
            }
        }
        
        header.setBackground(headerColor);
        header.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        header.setMaximumSize(new Dimension(2000, 50));
        
        JLabel eventName = new JLabel("📅 " + event.getEventName());
        eventName.setFont(new Font("Arial", Font.BOLD, 18));
        eventName.setForeground(textColor);
        header.add(eventName, BorderLayout.WEST);
        
        JLabel eventDate = new JLabel(event.getStartDate());
        eventDate.setFont(new Font("Arial", Font.PLAIN, 14));
        eventDate.setForeground(textColor);
        header.add(eventDate, BorderLayout.EAST);
        
        return header;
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
        
        // Right panel - status and sign-in button
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(new Color(45, 45, 45));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 15));
        GridBagConstraints rightGbc = new GridBagConstraints();
        rightGbc.anchor = GridBagConstraints.EAST;
        rightGbc.insets = new Insets(5, 0, 5, 0);
        rightGbc.fill = GridBagConstraints.HORIZONTAL;
        rightGbc.gridx = 0;
        
        // Check if session is today and not signed in
        LocalDate today = LocalDate.now();
        LocalDate sessionDate = session.getStartTime().toLocalDate();
        boolean isToday = today.equals(sessionDate);
        boolean isSignedIn = eventService.isSpeakerSignedIn(session.getSessionId(), ((Speaker) currentUser).getSpeakerId());
        
        // Get event to check if completed
        Event event = eventService.getEventById(session.getEventId());
        boolean isEventCompleted = event != null && "COMPLETED".equals(event.getStatus());
        
        if (isToday && !isSignedIn && !isEventCompleted && session.getStatus() != SessionStatus.COMPLETED) {
            rightGbc.gridy = 1;
            RoundedButton signInBtn = new RoundedButton("✓ Check In");
            signInBtn.setNormalBgColor(new Color(46, 204, 113));
            signInBtn.setSelectedBgColor(new Color(39, 174, 96));
            signInBtn.setPreferredSize(new Dimension(100, 30));
            signInBtn.addActionListener(e -> showSpeakerCheckInDialog(session, event));
            rightPanel.add(signInBtn, rightGbc);
        } else if (isSignedIn) {
            rightGbc.gridy = 1;
            JLabel signedInLabel = new JLabel("✓ Checked In");
            signedInLabel.setFont(new Font("Arial", Font.BOLD, 12));
            signedInLabel.setForeground(new Color(46, 204, 113));
            rightPanel.add(signedInLabel, rightGbc);
        } else if (isEventCompleted) {
            rightGbc.gridy = 1;
            JLabel completedLabel = new JLabel("Event Completed");
            completedLabel.setFont(new Font("Arial", Font.PLAIN, 11));
            completedLabel.setForeground(Color.RED);
            rightPanel.add(completedLabel, rightGbc);
        }
        
        card.add(rightPanel, BorderLayout.EAST);
        
        return card;
    }

    private void showSpeakerCheckInDialog(Session session, Event event) {
        AttendanceCodeDialog dialog = new AttendanceCodeDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this), 
            session.getTitle()
        );
        dialog.setVisible(true);
        
        if (dialog.isConfirmed()) {
            String enteredCode = dialog.getEnteredCode();
            String actualCode = event.getAttendanceCode();
            
            if (actualCode != null && actualCode.equals(enteredCode)) {
                // Mark speaker as signed in
                boolean success = eventService.SpeakerSignIn(session.getSessionId(), ((Speaker) currentUser).getSpeakerId());
                
                if (success) {
                    JOptionPane.showMessageDialog(this,
                        "✅ Check-in successful!\nWelcome to session: " + session.getTitle(),
                        "Check-In Success",
                        JOptionPane.INFORMATION_MESSAGE);
                    loadMySessions(); // Refresh to update the button
                } else {
                    JOptionPane.showMessageDialog(this,
                        "❌ Failed to check in. Please try again.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this,
                    "❌ Invalid attendance code!\nPlease try again.",
                    "Check-In Failed",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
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
    
    private void showNoSessionsMessage(String message) {
        sessionsPanel.removeAll();
        noSessionsLabel.setText(message);
        noSessionsLabel.setVisible(true);
        scrollPane.setVisible(false);
        sessionsPanel.revalidate();
        sessionsPanel.repaint();
    }
    
    public void refreshData() {
        loadMySessions();
    }
}