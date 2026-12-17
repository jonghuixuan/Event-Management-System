package gui.panels;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.List;

import model.Event;
import model.TicketClass;
import gui.MainFrame;
import gui.components.DesignColour;
import service.EventManagementService;

public class UserManagementPanel extends JPanel {

    private MainFrame mainFrame;
    private JPanel gridContainer;
    private EventManagementService eventService;
    private List<Event> events;
    private JTextField searchField;

    public UserManagementPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.eventService = mainFrame.getEventService();
        this.events = eventService.getPublishedEvents();

        setBackground(DesignColour.BG_DARK);
        setLayout(new BorderLayout());

        // 1. Sidebar Highlight
        JLabel sideLabel = mainFrame.getUserManagementLbl();
        if (sideLabel != null) {
            sideLabel.setOpaque(true);
            sideLabel.setBackground(DesignColour.HEADER_GRAY);
            sideLabel.setForeground(Color.BLACK);
            sideLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        }

        // --- Header & Search Bar ---
        JPanel northPanel = new JPanel();
        northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));
        northPanel.setOpaque(false);
        northPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 20, 40));

        JLabel title = new JLabel("User Management");
        title.setFont(new Font("Arial", Font.PLAIN, 36));
        title.setForeground(Color.WHITE);
        title.setBounds(50,20,300,30);
        

        // --- SEARCH BAR ---
        searchField = new JTextField("Search Event...");
        searchField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        searchField.setPreferredSize(new Dimension(800, 45));
        searchField.setBackground(DesignColour.HEADER_GRAY);
        searchField.setForeground(Color.GRAY);
        searchField.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        searchField.setFont(new Font("Arial", Font.ITALIC, 16));
        searchField.setAlignmentX(Component.LEFT_ALIGNMENT);

        searchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (searchField.getText().equals("Search Event...")) {
                    searchField.setText("");
                    searchField.setForeground(Color.BLACK);
                    searchField.setFont(new Font("Arial", Font.PLAIN, 16));
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setForeground(Color.GRAY);
                    searchField.setFont(new Font("Arial", Font.ITALIC, 16));
                    searchField.setText("Search Event...");
                }
            }
        });
        // Add search functionality
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String searchText = searchField.getText().toLowerCase();
                if(searchText.equals("search event...") || searchText.isEmpty()) {
                    loadEvents(events); // Load all events if search is empty
                } else{
                    List<Event> filteredEvents = events.stream()
                        .filter(event -> event.getEventName().toLowerCase().contains(searchText))
                        .toList();
                    loadEvents(filteredEvents);
                }
            }
        });
        northPanel.add(title);
        northPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        northPanel.add(searchField);
        add(northPanel, BorderLayout.NORTH);

        // --- Grid Container ---
        gridContainer = new JPanel(new GridLayout(0, 2, 40, 40));
        gridContainer.setOpaque(false);

        JPanel gridWrapper = new JPanel(new BorderLayout());
        gridWrapper.setOpaque(false);
        gridWrapper.setBorder(BorderFactory.createEmptyBorder(20, 40, 40, 40));
        gridWrapper.add(gridContainer, BorderLayout.NORTH);

        loadEvents(events); // Load all events initially

        JScrollPane scrollPane = new JScrollPane(gridWrapper);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadEvents(List<Event> eventsToLoad) {
        gridContainer.removeAll();
    
        if (eventsToLoad.isEmpty()) {
            JLabel noEvents = new JLabel("No events found.");
            noEvents.setForeground(DesignColour.TEXT_WHITE);
            noEvents.setFont(new Font("Arial", Font.PLAIN, 18));
            noEvents.setHorizontalAlignment(SwingConstants.CENTER);
            gridContainer.add(noEvents);
        } else {
            for (Event event : eventsToLoad) {
                // Get FRESH ticket classes directly from service (which reads from file)
                List<TicketClass> classes = eventService.getTicketClassesForEvent(event.getEventId());
                
                int totalTicketsSold = 0;
                int totalMaxTickets = 0;
                if (classes != null && !classes.isEmpty()) {
                    for (TicketClass tc : classes) {
                        totalTicketsSold += tc.getSoldCount();
                        totalMaxTickets += tc.getMaxQuantity();
                        System.out.println("  " + tc.getType() + ": Sold=" + tc.getSoldCount() + ", Max=" + tc.getMaxQuantity());
                    }
                } else {
                    System.out.println("  WARNING: No ticket classes found for this event!");
                }
                
                System.out.println("  TOTAL: Sold=" + totalTicketsSold + ", Max=" + totalMaxTickets);
                
                // Get attendee count for this event
                int attendeeCount = eventService.getAttendeeCount(event.getEventId());
                System.out.println("  Attendee count: " + attendeeCount);
                
                addEventCard(event, attendeeCount, totalTicketsSold, totalMaxTickets);
            }
        }
        
        gridContainer.revalidate();
        gridContainer.repaint();
    }

    /**
     * Create an event card using Event object
     */
    private void addEventCard(Event event, int attendeeCount, int totalTicketsSold, int totalMaxTickets) {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(300, 240));
        card.setBackground(DesignColour.BORDER_LIGHT);
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Event Name
        JLabel titleLbl = new JLabel(event.getEventName());
        titleLbl.setFont(new Font("Arial", Font.PLAIN, 24));
        titleLbl.setForeground(Color.BLACK);
        titleLbl.setBounds(20, 20, 260, 35);
        card.add(titleLbl);

        // Event Date
        JLabel dateLbl = new JLabel("Date: " + event.getStartDate());
        dateLbl.setFont(new Font("Arial", Font.PLAIN, 12));
        dateLbl.setForeground(Color.BLACK);
        dateLbl.setBounds(20, 65, 260, 20);
        card.add(dateLbl);

        // Event Type
        JLabel typeLbl = new JLabel("Type: " + event.getEventType().getDisplayName());
        typeLbl.setFont(new Font("Arial", Font.PLAIN, 12));
        typeLbl.setForeground(Color.BLACK);
        typeLbl.setBounds(20, 85, 260, 20);
        card.add(typeLbl);

        // Location
        JLabel locLbl = new JLabel("Location: " + event.getEventVenue());
        locLbl.setFont(new Font("Arial", Font.PLAIN, 12));
        locLbl.setForeground(Color.BLACK);
        locLbl.setBounds(20, 105, 260, 20);
        card.add(locLbl);

        // Tickets info
        JLabel ticketsLbl = new JLabel("Tickets: " + totalTicketsSold + " sold / " + totalMaxTickets + " total");
        ticketsLbl.setFont(new Font("Arial", Font.PLAIN, 12));
        ticketsLbl.setForeground(Color.BLACK);
        ticketsLbl.setBounds(20, 125, 260, 20);
        card.add(ticketsLbl);

        // Registered Link (unique attendees)
        JLabel linkLbl = new JLabel("<html><u>" + attendeeCount + " Attendee" + (attendeeCount != 1 ? "s" : "") + "</u></html>", SwingConstants.CENTER);
        linkLbl.setFont(new Font("Arial", Font.PLAIN, 14));
        linkLbl.setForeground(Color.BLACK);
        linkLbl.setBounds(0, 190, 300, 20);
        linkLbl.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.add(linkLbl);

        linkLbl.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                mainFrame.showAttendeeListPanel(event.getEventId(), event.getEventName());
            }
        });

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                mainFrame.showAttendeeListPanel(event.getEventId(), event.getEventName());
            }
        });

        gridContainer.add(card);
    }
    
    // Refresh the panel (call when returning to this panel)
    public void refreshData() {
       System.out.println("=== REFRESHING USER MANAGEMENT PANEL ===");
    
        // Force reload events from service (this will read from file and refresh ticket classes)
        this.events = eventService.getPublishedEvents();
        
        // Double-check each event's ticket sold count
        for (Event event : this.events) {
            List<TicketClass> classes = eventService.getTicketClassesForEvent(event.getEventId());
            int totalSold = 0;
            int totalMax = 0;
            for (TicketClass tc : classes) {
                totalSold += tc.getSoldCount();
                totalMax += tc.getMaxQuantity();
                System.out.println("  " + event.getEventName() + " - " + tc.getType() + ": Sold=" + tc.getSoldCount());
            }
            System.out.println("  Total for " + event.getEventName() + ": " + totalSold + " sold / " + totalMax + " total");
        }
        
        // Reload the search field text if needed
        String currentSearch = searchField.getText();
        if (currentSearch.equals("Search Event...") || currentSearch.isEmpty()) {
            loadEvents(this.events);
        } else {
            List<Event> filteredEvents = this.events.stream()
                .filter(event -> event.getEventName().toLowerCase().contains(currentSearch.toLowerCase()))
                .toList();
            loadEvents(filteredEvents);
        }
    }
}