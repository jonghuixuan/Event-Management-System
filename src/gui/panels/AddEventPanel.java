package gui.panels;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import enums.Enums.EventType;
import enums.Enums.SessionStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

import gui.MainFrame;
import gui.components.*;
import service.*;
import model.*;
import model.Event;

public class AddEventPanel extends JPanel {

    private MainFrame mainFrame;
    private EventManagementService eventService;
    private UserManager userManager;
    
    // Form fields
    private JTextField eventNameField;
    private JComboBox<String> dayCombo;
    private JComboBox<String> monthCombo;
    private JComboBox<String> yearCombo;
    private JComboBox<String> startTimeCombo;
    private JComboBox<String> endTimeCombo;
    private JTextField locationField;
    private JTextField seatsField;
    private JTextArea descriptionArea;
    private JComboBox<String> eventTypeCombo;
    private JTextField vipQuantity;
    private JTextField earlyBirdQuantity;
    private JTextField standardQuantity;
    // Flag to prevent recursive updates of total seats
    private boolean isUpdating = false;
    // For Edit Mode
    private Event editingEvent; // null for add mode, set for edit mode
    private boolean isEditMode = false;
    // 
    private DefaultListModel<String> sessionListModel;
    private JList<String> sessionList;
    private JPanel sessionsPanel;
    private List<Session> tempSessions;  // Store sessions before saving event

    private int selectedSpeakerId = -1; // To track selected speaker for sessions
    private static int tempSessionIdCounter = -1;
    
    // Constructor for ADD Mode - original
    public AddEventPanel(MainFrame mainFrame){
        this(mainFrame, null);
    }
    // Constructor for EDIT Mode - pass existing event
    public AddEventPanel(MainFrame mainFrame, Event eventToEdit) {
        this.mainFrame = mainFrame;
        this.eventService = mainFrame.getEventService();
        this.eventService.setUserManager(mainFrame.getUserManager());
        this.userManager = mainFrame.getUserManager();
        this.editingEvent = eventToEdit;
        this.isEditMode = (eventToEdit != null);
        this.tempSessions = new ArrayList<>();

        // ✅ Check if event is completed and prevent editing
        if (isEditMode && editingEvent != null && editingEvent.isCompleted()) {
            JOptionPane.showMessageDialog(mainFrame,
                "❌ Cannot edit a completed event!\n\n" +
                "Event '" + editingEvent.getEventName() + "' has already been completed.\n" +
                "Completed events cannot be modified.",
                "Edit Not Allowed",
                JOptionPane.WARNING_MESSAGE);
            // Return to events panel instead of showing edit form
            mainFrame.showEventsPanel();
            return;
        }
        
        // Load existing sessions if in edit mode
        if (isEditMode && editingEvent != null) {
            // Load sessions from the event
            List<Session> existingSessions = eventService.getSessionsForEvent(editingEvent.getEventId());
            if (existingSessions != null && !existingSessions.isEmpty()) {
                // Create DEEP COPY to avoid reference issues
                for (Session session : existingSessions) {
                    Session copy = new Session(
                        session.getSessionId(),
                        session.getEventId(),
                        session.getTitle(),
                        session.getDescription(),
                        session.getStartTime(),
                        session.getEndTime(),
                        session.getRoom(),
                        session.getCapacity(),
                        session.getRegisteredCount(),
                        new ArrayList<>(session.getSpeakerIds()),
                        session.getStatus(),
                        session.getSlidesPath(),
                        session.getHandoutsPath()
                    );
                    copy.setSignedInSpeakerIds(new ArrayList<>(session.getSignedInSpeakerIds()));
                    copy.setCompleted(session.isCompleted());
                    this.tempSessions.add(copy);
                }
                for (Session session : tempSessions) {
                    System.out.println("Loaded session: " + session.getTitle() + " (ID: " + session.getSessionId() + ")");
                }
                System.out.println("Loaded " + existingSessions.size() + " existing sessions for event " + editingEvent.getEventName());
            }
        }

        setLayout(new BorderLayout());
        setBackground(DesignColour.BG_DARK);

        createForm();

        if(isEditMode){
            populateFormWithEventData();
            // Populate session list after loading
            populateSessionList();
        }
    }

    private void populateSessionList() {
        // Clear existing model
        sessionListModel.clear();
        
        // Add all sessions to the list
        for (Session session : tempSessions) {
            sessionListModel.addElement(session.getTitle() + " - " + 
                session.getStartTime() + " to " + session.getEndTime() + 
                " (Room / Hall: " + session.getRoom() + ")");
        }
        
        System.out.println("Populated " + tempSessions.size() + " sessions in the list");
    }

    private void populateFormWithEventData(){
        // Set event name
        eventNameField.setText(editingEvent.getEventName());

        // Set event type
        String eventTypeName = editingEvent.getEventType().getDisplayName();
        for (int i = 0; i < eventTypeCombo.getItemCount(); i++) {
            if (eventTypeCombo.getItemAt(i).equals(eventTypeName)) {
                eventTypeCombo.setSelectedIndex(i);
                break;
            }
        }
        
        // Set date
        LocalDateTime dateTime = editingEvent.getStartDateTime();
        dayCombo.setSelectedItem(String.valueOf(dateTime.getDayOfMonth()));
        monthCombo.setSelectedIndex(dateTime.getMonthValue() - 1);
        yearCombo.setSelectedItem(String.valueOf(dateTime.getYear()));
        
        // Set start time
        int startHour = dateTime.getHour();
        for (int i = 0; i < startTimeCombo.getItemCount(); i++) {
            String timeStr = startTimeCombo.getItemAt(i);
            int hour = parseTimeTo24Hour(timeStr);
            if (hour == startHour) {
                startTimeCombo.setSelectedIndex(i);
                break;
            }
        }
        
        // Set end time
        int endHour = editingEvent.getEndDateTime().getHour();
        for (int i = 0; i < endTimeCombo.getItemCount(); i++) {
            String timeStr = endTimeCombo.getItemAt(i);
            int hour = parseTimeTo24Hour(timeStr);
            if (hour == endHour) {
                endTimeCombo.setSelectedIndex(i);
                break;
            }
        }
        
        // Set location
        locationField.setText(editingEvent.getEventVenue());
        
        // Set seats and ticket quantities from TicketClass
        List<TicketClass> ticketClasses = editingEvent.getTicketClasses();
        for (TicketClass tc : ticketClasses) {
            switch (tc.getType()) {
                case VIP:
                    vipQuantity.setText(String.valueOf(tc.getMaxQuantity()));
                    break;
                case EARLY_BIRD:
                    earlyBirdQuantity.setText(String.valueOf(tc.getMaxQuantity()));
                    break;
                case STANDARD:
                    standardQuantity.setText(String.valueOf(tc.getMaxQuantity()));
                    break;
            }
        }
        
        // Set description
        descriptionArea.setText(editingEvent.getEventDescription());
        
        // Calculate and set total seats
        calculateTotalSeats();
        
        // Load sessions (if any)
        if (tempSessions != null && !tempSessions.isEmpty()) {
            populateSessionList();
        }
    }

    private void createForm(){
        sessionListModel = new DefaultListModel<>();
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(DesignColour.BG_DARK);
        mainContent.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // --- Title ---
        JLabel title = new JLabel(isEditMode ? "Edit Event" : "Add Event");
        title.setFont(new Font("Arial", Font.PLAIN, 36));
        title.setForeground(DesignColour.TEXT_WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainContent.add(title);
        mainContent.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // --- Form Panel using GridBagLayout for responsive sizing ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(DesignColour.BG_DARK);
        formPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.NONE;

        // Row 0: Event Name
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel nameLabel = new JLabel("Event Name:");
        nameLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        nameLabel.setForeground(DesignColour.TEXT_WHITE);
        formPanel.add(nameLabel, gbc);
        
        gbc.gridx = 1;
        eventNameField = new JTextField();
        eventNameField.setColumns(35);
        eventNameField.setBackground(DesignColour.HEADER_GRAY);
        eventNameField.setFont(new Font("Arial", Font.PLAIN, 14));
        eventNameField.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        formPanel.add(eventNameField, gbc);

        // Row 1: Event Type
        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel typeLabel = new JLabel("Event Type:");
        typeLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        typeLabel.setForeground(DesignColour.TEXT_WHITE);
        formPanel.add(typeLabel, gbc);
        
        gbc.gridx = 1;
        String[] eventTypes = {"Conference", "Concert", "Workshop", "Seminar"};
        eventTypeCombo = new JComboBox<>(eventTypes);
        eventTypeCombo.setBackground(DesignColour.HEADER_GRAY);
        eventTypeCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(eventTypeCombo, gbc);

        // Row 2: Event Date & Time
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel dateLabel = new JLabel("Event Date & Time:");
        dateLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        dateLabel.setForeground(DesignColour.TEXT_WHITE);
        formPanel.add(dateLabel, gbc);
        
        gbc.gridx = 1;
        JPanel dateTimePanel = new JPanel(new GridBagLayout());
        dateTimePanel.setBackground(DesignColour.BG_DARK);
        
        GridBagConstraints dtGbc = new GridBagConstraints();
        dtGbc.insets = new Insets(5, 5, 5, 5);
        dtGbc.anchor = GridBagConstraints.WEST;

        // Date row
        dtGbc.gridx = 0;
        dtGbc.gridy = 0;
        JLabel dateOnlyLabel = new JLabel("Date:");
        dateOnlyLabel.setForeground(DesignColour.TEXT_WHITE);
        dateTimePanel.add(dateOnlyLabel, dtGbc);

        dtGbc.gridx = 1;
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        datePanel.setBackground(DesignColour.BG_DARK);

        String[] days = new String[31];
        for (int d = 0; d < 31; d++) days[d] = String.valueOf(d + 1);
        dayCombo = new JComboBox<>(days);
        dayCombo.setPreferredSize(new Dimension(70, 35));
        dayCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", 
                           "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        monthCombo = new JComboBox<>(months);
        monthCombo.setPreferredSize(new Dimension(90, 35));
        monthCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        
        int currentYear = LocalDate.now().getYear();
        String[] years = new String[3];  // Current year + 2 future years
        for (int i = 0; i < 3; i++) {
            years[i] = String.valueOf(currentYear + i);
        }
        yearCombo = new JComboBox<>(years);
        yearCombo.setSelectedIndex(0);
        yearCombo.setPreferredSize(new Dimension(80, 35));
        yearCombo.setFont(new Font("Arial", Font.PLAIN, 14));

        datePanel.add(dayCombo);
        datePanel.add(monthCombo);
        datePanel.add(yearCombo);
        dateTimePanel.add(datePanel, dtGbc);
        
        dtGbc.gridx = 1;
        // Create time slots 9 AM to 10 PM
        String[] timeSlots = createTimeSlots();
        
        // Start Time row
        dtGbc.gridx = 0;
        dtGbc.gridy = 1;
        JLabel startLabel = new JLabel("Start Time:");
        startLabel.setForeground(DesignColour.TEXT_WHITE);
        dateTimePanel.add(startLabel, dtGbc);

        dtGbc.gridx = 1;
        startTimeCombo = new JComboBox<>(timeSlots);
        startTimeCombo.setPreferredSize(new Dimension(100, 35));
        startTimeCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        startTimeCombo.addActionListener(e -> updateEndTimeOptions());
        dateTimePanel.add(startTimeCombo, dtGbc);

        // End Time row
        dtGbc.gridx = 0;
        dtGbc.gridy = 2;
        JLabel endLabel = new JLabel("End Time:");
        endLabel.setForeground(DesignColour.TEXT_WHITE);
        dateTimePanel.add(endLabel, dtGbc);

        dtGbc.gridx = 1;
        endTimeCombo = new JComboBox<>(timeSlots);
        endTimeCombo.setPreferredSize(new Dimension(100, 35));
        endTimeCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        dateTimePanel.add(endTimeCombo, dtGbc);

        formPanel.add(dateTimePanel, gbc);

        // Row 2.5: Session management panel (visible only for conferences)
        gbc.gridx = 0;
        gbc.gridy = 3;  // Adjust row number based on your layout
        JLabel sessionsLabel = new JLabel("Sessions (for Conference):");
        sessionsLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        sessionsLabel.setForeground(DesignColour.TEXT_WHITE);
        formPanel.add(sessionsLabel, gbc);

        gbc.gridx = 1;
        sessionsPanel = new JPanel(new BorderLayout());
        sessionsPanel.setBackground(DesignColour.BG_DARK);
        sessionsPanel.setBorder(BorderFactory.createLineBorder(DesignColour.HEADER_GRAY, 1));
        sessionsPanel.setPreferredSize(new Dimension(480, 200));
        sessionsPanel.setVisible(false);  // Hidden by default

        // Session list
        sessionListModel = new DefaultListModel<>();
        sessionList = new JList<>(sessionListModel);
        sessionList.setFont(new Font("Arial", Font.PLAIN, 16));
        sessionList.setBackground(DesignColour.HEADER_GRAY);
        sessionList.setForeground(Color.BLACK);
        sessionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listScroll = new JScrollPane(sessionList);
        listScroll.setPreferredSize(new Dimension(460, 120));
        sessionsPanel.add(listScroll, BorderLayout.CENTER);

        // Buttons panel
        JPanel sessionButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        sessionButtons.setBackground(DesignColour.BG_DARK);

        RoundedButton addSessionBtn = new RoundedButton("+ Add Session");
        addSessionBtn.setPreferredSize(new Dimension(110, 30));
        addSessionBtn.addActionListener(e -> showAddSessionDialog());

        RoundedButton editSessionBtn = new RoundedButton("Edit");
        editSessionBtn.setPreferredSize(new Dimension(80, 30));
        editSessionBtn.addActionListener(e -> showEditSessionDialog());

        RoundedButton removeSessionBtn = new RoundedButton("Remove");
        removeSessionBtn.setPreferredSize(new Dimension(90, 30));
        removeSessionBtn.addActionListener(e -> removeSelectedSession());

        sessionButtons.add(addSessionBtn);
        sessionButtons.add(editSessionBtn);
        sessionButtons.add(removeSessionBtn);
        sessionsPanel.add(sessionButtons, BorderLayout.SOUTH);

        formPanel.add(sessionsPanel, gbc);

        // Show/hide sessions panel based on event type
        eventTypeCombo.addActionListener(e -> {
            String selected = (String) eventTypeCombo.getSelectedItem();
            boolean isConference = "Conference".equals(selected);
            sessionsPanel.setVisible(isConference);
        });

        // Row 3: Location
        gbc.gridx = 0;
        gbc.gridy = 4;
        JLabel locLabel = new JLabel("Location:");
        locLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        locLabel.setForeground(DesignColour.TEXT_WHITE);
        formPanel.add(locLabel, gbc);
        
        gbc.gridx = 1;
        locationField = new JTextField();
        locationField.setColumns(35);
        locationField.setBackground(DesignColour.HEADER_GRAY);
        locationField.setFont(new Font("Arial", Font.PLAIN, 14));
        locationField.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        formPanel.add(locationField, gbc);

        // Row 4: VIP Tickets
        gbc.gridx = 0;
        gbc.gridy = 5;
        JLabel vipLabel = new JLabel("VIP Tickets:");
        vipLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        vipLabel.setForeground(DesignColour.TEXT_WHITE);
        formPanel.add(vipLabel, gbc);
        
        gbc.gridx = 1;
        vipQuantity = new JTextField();
        vipQuantity.setColumns(8);
        vipQuantity.setBackground(DesignColour.HEADER_GRAY);
        vipQuantity.setFont(new Font("Arial", Font.PLAIN, 14));
        vipQuantity.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        vipQuantity.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != KeyEvent.VK_BACK_SPACE && c != KeyEvent.VK_DELETE) {
                    e.consume();
                    JOptionPane.showMessageDialog(vipQuantity, 
                        "Only numbers are allowed in this field!", 
                        "Invalid Input", 
                        JOptionPane.WARNING_MESSAGE);
                }
            }
        });
        formPanel.add(vipQuantity, gbc);

        // Row 5: Early Bird Tickets
        gbc.gridx = 0;
        gbc.gridy = 6;
        JLabel ebLabel = new JLabel("Early Bird Tickets:");
        ebLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        ebLabel.setForeground(DesignColour.TEXT_WHITE);
        formPanel.add(ebLabel, gbc);
        
        gbc.gridx = 1;
        earlyBirdQuantity = new JTextField();
        earlyBirdQuantity.setColumns(8);
        earlyBirdQuantity.setBackground(DesignColour.HEADER_GRAY);
        earlyBirdQuantity.setFont(new Font("Arial", Font.PLAIN, 14));
        earlyBirdQuantity.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        earlyBirdQuantity.addKeyListener(new KeyAdapter(){
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != KeyEvent.VK_BACK_SPACE && c != KeyEvent.VK_DELETE) {
                    e.consume();
                    JOptionPane.showMessageDialog(earlyBirdQuantity, 
                        "Only numbers are allowed in this field!", 
                        "Invalid Input", 
                        JOptionPane.WARNING_MESSAGE);
                }
            }
        });
        formPanel.add(earlyBirdQuantity, gbc);

        // Row 6: Standard Tickets
        gbc.gridx = 0;
        gbc.gridy = 7;
        JLabel stdLabel = new JLabel("Standard Tickets:");
        stdLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        stdLabel.setForeground(DesignColour.TEXT_WHITE);
        formPanel.add(stdLabel, gbc);
        
        gbc.gridx = 1;
        standardQuantity = new JTextField();
        standardQuantity.setColumns(8);
        standardQuantity.setBackground(DesignColour.HEADER_GRAY);
        standardQuantity.setFont(new Font("Arial", Font.PLAIN, 14));
        standardQuantity.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        standardQuantity.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != KeyEvent.VK_BACK_SPACE && c != KeyEvent.VK_DELETE) {
                    e.consume();
                    JOptionPane.showMessageDialog(standardQuantity, 
                        "Only numbers are allowed in this field!", 
                        "Invalid Input", 
                        JOptionPane.WARNING_MESSAGE);
                }
            }
        });
        formPanel.add(standardQuantity, gbc);

        // Row 7: Total Seats
        gbc.gridx = 0;
        gbc.gridy = 8;
        JLabel seatsLabel = new JLabel("Total Seats:");
        seatsLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        seatsLabel.setForeground(DesignColour.TEXT_WHITE);
        formPanel.add(seatsLabel, gbc);
        
        gbc.gridx = 1;
        seatsField = new JTextField();
        seatsField.setBackground(DesignColour.BG_DARK);
        seatsField.setFont(new Font("Arial", Font.BOLD, 14));
        seatsField.setForeground(Color.WHITE);
        seatsField.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        seatsField.setEditable(false);
        seatsField.setEnabled(true);
        formPanel.add(seatsField, gbc);

        // Row 8: Description
        gbc.gridx = 0;
        gbc.gridy = 9;
        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        descLabel.setForeground(DesignColour.TEXT_WHITE);
        formPanel.add(descLabel, gbc);
        
        gbc.gridx = 1;
        descriptionArea = new JTextArea(4, 35);
        descriptionArea.setMargin(new Insets(10, 15, 10, 15));
        descriptionArea.setBackground(DesignColour.HEADER_GRAY);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setFont(new Font("Arial", Font.PLAIN, 14));
        JScrollPane scroll = new JScrollPane(descriptionArea);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        formPanel.add(scroll, gbc);

        // Row 9: Buttons
        gbc.gridx = 0;
        gbc.gridy = 10;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBackground(DesignColour.BG_DARK);
        
        RoundedButton cancelBtn = new RoundedButton("Cancel");
        cancelBtn.setPreferredSize(new Dimension(120, 40));
        cancelBtn.setFont(new Font("Arial", Font.BOLD, 14));
        cancelBtn.addActionListener(e -> mainFrame.showEventsPanel());
        
        RoundedButton addBtn = new RoundedButton(isEditMode ? "Save Changes" : "+ Add Event");
        addBtn.setPreferredSize(new Dimension(150, 40));
        addBtn.setFont(new Font("Arial", Font.BOLD, 14));
        addBtn.addActionListener(e -> saveEvent());
        
        buttonPanel.add(cancelBtn);
        buttonPanel.add(addBtn);
        formPanel.add(buttonPanel, gbc);

        // Add form panel to main content
        mainContent.add(formPanel);

        // Add a rigid area at the bottom to ensure buttons are visible
        mainContent.add(Box.createRigidArea(new Dimension(0, 50)));  
        
        // Wrap in scroll pane for fullscreen support
        JScrollPane scrollPane = new JScrollPane(mainContent);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
        
        add(scrollPane, BorderLayout.CENTER);

        addQuantityListeners();

        setDefaultDate();
    }

    private JComboBox<String> createSpeakerComboBox() {
        JComboBox<String> combo = new JComboBox<>();
        combo.addItem("-- Select Speaker --");
        
        List<Speaker> speakers = userManager.getAllSpeakers();
        for (Speaker speaker : speakers) {
            String displayText = speaker.getSpeakerId() + " - " + speaker.getUsername() + " (" + speaker.getExpertise() + ")";
            combo.addItem(displayText);
        }
        
        // Store speaker IDs for later retrieval
        combo.putClientProperty("speakers", speakers);
        
        combo.addActionListener(e -> {
            int selectedIndex = combo.getSelectedIndex();
            if (selectedIndex > 0) {
                List<Speaker> speakerList = (List<Speaker>) combo.getClientProperty("speakers");
                if (speakerList != null && selectedIndex - 1 < speakerList.size()) {
                    selectedSpeakerId = speakerList.get(selectedIndex - 1).getSpeakerId();
                    System.out.println("Selected Speaker ID: " + selectedSpeakerId);
                }
            } else {
                selectedSpeakerId = -1;
            }
        });
        
        return combo;
    }

    private void updateEndTimeOptions() {
        String selectedStartTime = (String) startTimeCombo.getSelectedItem();
        if (selectedStartTime == null) return;
        
        // Get all time slots
        String[] allTimeSlots = createTimeSlots();
        
        // Find the index of selected start time
        int startIndex = -1;
        for (int i = 0; i < allTimeSlots.length; i++) {
            if (allTimeSlots[i].equals(selectedStartTime)) {
                startIndex = i;
                break;
            }
        }
        
        if (startIndex == -1) return;
        
        // Create new array with times AFTER start time (excluding start time itself)
        int endSlotCount = allTimeSlots.length - startIndex - 1;
        String[] endTimeSlots = new String[endSlotCount];
        for (int i = 0; i < endSlotCount; i++) {
            endTimeSlots[i] = allTimeSlots[startIndex + 1 + i];
        }
        
        // Save current selection
        String currentEndTime = (String) endTimeCombo.getSelectedItem();
        
        // Update the combo box model
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>(endTimeSlots);
        endTimeCombo.setModel(model);
        
        // Select the first available end time (1 hour after start by default)
        if (endTimeSlots.length > 0) {
            // Try to find a time close to 1 hour after start
            int defaultIndex = Math.min(1, endTimeSlots.length - 1);
            endTimeCombo.setSelectedIndex(defaultIndex);
        }
        
        // If the previously selected end time is still valid, restore it
        if (currentEndTime != null) {
            for (int i = 0; i < endTimeSlots.length; i++) {
                if (endTimeSlots[i].equals(currentEndTime)) {
                    endTimeCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private String[] createTimeSlots() {
        String[] slots = new String[14];
        for (int t = 0; t < 14; t++) {
            int hour = 9 + t;
            String ampm = hour < 12 ? "AM" : "PM";
            int displayHour = hour > 12 ? hour - 12 : hour;
            if (displayHour == 0) displayHour = 12;
            slots[t] = String.format("%d:00 %s", displayHour, ampm);
        }
        return slots;
    }

    private void addQuantityListeners() {
        DocumentListener listener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { calculateTotalSeats(); }
            @Override
            public void removeUpdate(DocumentEvent e) { calculateTotalSeats(); }
            @Override
            public void changedUpdate(DocumentEvent e) { calculateTotalSeats(); }
        };
        
        vipQuantity.getDocument().addDocumentListener(listener);
        earlyBirdQuantity.getDocument().addDocumentListener(listener);
        standardQuantity.getDocument().addDocumentListener(listener);
    }

     // Auto-calculate total seats
    private void calculateTotalSeats() {
        if (isUpdating) return;
        isUpdating = true;
        
        try {
            int vip = parseQuantity(vipQuantity.getText());
            int earlyBird = parseQuantity(earlyBirdQuantity.getText());
            int standard = parseQuantity(standardQuantity.getText());
            
            int total = vip + earlyBird + standard;
            seatsField.setText(String.valueOf(total));

        } catch (NumberFormatException e) {
            seatsField.setText("0");
        }
        
        isUpdating = false;
    }

    private int parseQuantity(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void setDefaultDate(){
        LocalDate today = LocalDate.now();
        dayCombo.setSelectedItem(String.valueOf(today.getDayOfMonth()));
        monthCombo.setSelectedIndex(today.getMonthValue() - 1);
        yearCombo.setSelectedItem(String.valueOf(today.getYear()));
        startTimeCombo.setSelectedIndex(5); // Default to 2:00 PM
    }

    private void saveEvent(){
        if (isEditMode && editingEvent != null && editingEvent.isCompleted()) {
            JOptionPane.showMessageDialog(this,
                "❌ Cannot save changes to a completed event!\n\n" +
                "Event '" + editingEvent.getEventName() + "' has already been completed.",
                "Save Not Allowed",
                JOptionPane.WARNING_MESSAGE);
            mainFrame.showEventsPanel();
            return;
        }
        String eventName = eventNameField.getText().trim();
        String eventType = (String) eventTypeCombo.getSelectedItem();
        String location = locationField.getText().trim();
        String seatsText = seatsField.getText().trim();
        String description = descriptionArea.getText().trim();

        String vipQtyText = vipQuantity.getText().trim();
        String earlyBirdQtyText = earlyBirdQuantity.getText().trim();
        String standardQtyText = standardQuantity.getText().trim();
        
        // Validation
        if (!isValidText(eventName) || !isValidText(location) || !isValidDescription(description)) {
            JOptionPane.showMessageDialog(this, "Invalid characters in form fields.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        User currentUser = userManager.getCurrentUser();
        if (currentUser == null || !(currentUser instanceof Organizer)) {
            JOptionPane.showMessageDialog(this, "Please login as organizer!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int organizerId = ((Organizer) currentUser).getOrganizerId();
        
        if (eventName.isEmpty() || location.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in required fields!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int vipQty = parseQuantity(vipQtyText);
        int earlyBirdQty = parseQuantity(earlyBirdQtyText);
        int standardQty = parseQuantity(standardQtyText);
        int seats = Integer.parseInt(seatsField.getText());

        if (vipQty < 0 || earlyBirdQty < 0 || standardQty < 0) {
            JOptionPane.showMessageDialog(this, 
                "❌ Ticket quantities cannot be negative!",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (vipQty == 0 && earlyBirdQty == 0 && standardQty == 0) {
            JOptionPane.showMessageDialog(this, 
                "❌ At least one ticket type must have quantity greater than 0!",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Date/Time construction
        int day = Integer.parseInt((String) dayCombo.getSelectedItem());
        int month = monthCombo.getSelectedIndex() + 1;
        int year = Integer.parseInt((String) yearCombo.getSelectedItem());
        int startHour = parseTimeTo24Hour((String) startTimeCombo.getSelectedItem());
        int endHour = parseTimeTo24Hour((String) endTimeCombo.getSelectedItem());
        
        LocalDateTime startDateTime = LocalDateTime.of(year, month, day, startHour, 0);
        LocalDateTime endDateTime = LocalDateTime.of(year, month, day, endHour, 0);
        LocalDate selectedDate = LocalDate.of(year, month, day);
        LocalDate today = LocalDate.now();

        // Check if selected date is in the past
        if (selectedDate.isBefore(today)) {
            JOptionPane.showMessageDialog(this, 
                "❌ Event cannot be created on a past date!\n\n" +
                "Selected date: " + selectedDate + "\n" +
                "Today's date: " + today + "\n\n" +
                "Please select a future date.",
                "Invalid Date", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Check if the event time is in the past for today's date
        if (selectedDate.equals(today) && startDateTime.isBefore(LocalDateTime.now())) {
            JOptionPane.showMessageDialog(this, 
                "❌ Event cannot be created in the past!\n\n" +
                "Selected time: " + startTimeCombo.getSelectedItem() + "\n" +
                "Current time: " + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("hh:mm a")) + "\n\n" +
                "Please select a future time.",
                "Invalid Time", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // ADD SESSION VALIDATION 
        if (!tempSessions.isEmpty()) {
            LocalDateTime newEventStart = startDateTime;
            LocalDateTime newEventEnd = endDateTime;
            
            for (Session session : tempSessions) {
                LocalDateTime sessionStart = session.getStartTime();
                LocalDateTime sessionEnd = session.getEndTime();
                
                if (sessionStart.isBefore(newEventStart)) {
                    JOptionPane.showMessageDialog(this, 
                        String.format("❌ Session '%s' starts before the event!\n\n" +
                                    "Event starts at: %s\n" +
                                    "Session starts at: %s\n\n" +
                                    "Please update the session time.",
                                    session.getTitle(),
                                    newEventStart.toLocalTime(),
                                    sessionStart.toLocalTime()),
                        "Invalid Session Time", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                if (sessionEnd.isAfter(newEventEnd)) {
                    JOptionPane.showMessageDialog(this, 
                        String.format("❌ Session '%s' ends after the event!\n\n" +
                                    "Event ends at: %s\n" +
                                    "Session ends at: %s\n\n" +
                                    "Please update the session time.",
                                    session.getTitle(),
                                    newEventEnd.toLocalTime(),
                                    sessionEnd.toLocalTime()),
                        "Invalid Session Time", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                if (sessionStart.toLocalDate().isBefore(newEventStart.toLocalDate()) || 
                    sessionStart.toLocalDate().isAfter(newEventEnd.toLocalDate())) {
                    JOptionPane.showMessageDialog(this, 
                        String.format("❌ Session '%s' date is outside the event date range!\n\n" +
                                    "Event date: %s\n" +
                                    "Session date: %s\n\n" +
                                    "Please update the session date.",
                                    session.getTitle(),
                                    newEventStart.toLocalDate(),
                                    sessionStart.toLocalDate()),
                        "Invalid Session Date", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }
        }

        try {
            if (isEditMode && editingEvent != null) {
                // 1. Update Core Event Data
                editingEvent.setEventName(eventName);
                editingEvent.setDescription(description);
                editingEvent.setEventType(EventType.fromString(eventType));
                editingEvent.setStartDateTime(startDateTime);
                editingEvent.setEndDateTime(endDateTime);
                editingEvent.setEventVenue(location);
                editingEvent.setEventCapacity(seats);
                
                updateTicketClasses(editingEvent.getEventId(), vipQty, earlyBirdQty, standardQty);
                eventService.updateEvent(editingEvent);
                
                // 2. FIXED SESSION LOGIC
                // Get what's currently in the DB to determine what to delete
                List<Session> sessionsInDB = eventService.getSessionsForEvent(editingEvent.getEventId());
                Set<Integer> keptSessionIds = new HashSet<>();
                System.out.println("=== BEFORE SAVING SESSIONS ===");
                for (Session s : tempSessions) {
                    System.out.println("TempSession: " + s.getTitle() + " (ID: " + s.getSessionId() + ")");
                }
                // Process the sessions currently in the UI (tempSessions)
                for (Session tempSession : tempSessions) {
                    tempSession.setEventId(editingEvent.getEventId());
                    
                    if (tempSession.getSessionId() > 0) {
                        // This session already exists in the DB - UPDATE it
                        eventService.updateSession(tempSession);
                        keptSessionIds.add(tempSession.getSessionId());
                        System.out.println("Updated existing session: " + tempSession.getTitle());
                    } else {
                        // This is a new session added during edit - ADD it
                        eventService.addSessionToEvent(editingEvent.getEventId(), tempSession);
                        System.out.println("Added new session: " + tempSession.getTitle());
                    }
                }
                
                // 3. Delete sessions that are in the DB but were removed from the UI list
                if (sessionsInDB != null) {
                    for (Session dbSession : sessionsInDB) {
                        if (!keptSessionIds.contains(dbSession.getSessionId())) {
                            eventService.deleteSession(dbSession.getSessionId());
                            System.out.println("Deleted removed session: ID " + dbSession.getSessionId());
                        }
                    }
                }
                
                JOptionPane.showMessageDialog(this, "✅ Event and Sessions Updated Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    
            } else {
                // New Event Mode
                Event event = eventService.createEventWithQuantities(
                    organizerId, eventName, description, eventType,
                    startDateTime, endDateTime, location, seats, 
                    vipQty, earlyBirdQty, standardQty
                );
                
                for (Session session : tempSessions) {
                    session.setEventId(event.getEventId());
                    eventService.addSessionToEvent(event.getEventId(), session);
                }
                
                JOptionPane.showMessageDialog(this, "✅ Event Added Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
            }
            
            // Refresh and Return
            if (mainFrame.getEventsPanel() != null) {
                mainFrame.getEventsPanel().refreshEvents();
            }
            mainFrame.showEventsPanel();
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    
    private void updateTicketClasses(int eventId, int vipQty, int earlyBirdQty, int standardQty){
        List<TicketClass> existingClasses = eventService.getTicketClassesForEvent(eventId);
    
        if (existingClasses == null || existingClasses.isEmpty()) {
            System.out.println("No existing ticket classes found for event " + eventId);
            return;
        }
        
        for (TicketClass tc : existingClasses) {
            switch (tc.getType()) {
                case VIP:
                    tc.setMaxQuantity(vipQty);
                    System.out.println("Updated VIP max quantity to: " + vipQty);
                    break;
                case EARLY_BIRD:
                    tc.setMaxQuantity(earlyBirdQty);
                    System.out.println("Updated Early Bird max quantity to: " + earlyBirdQty);
                    break;
                case STANDARD:
                    tc.setMaxQuantity(standardQty);
                    System.out.println("Updated Standard max quantity to: " + standardQty);
                    break;
            }
        }
        
        // Save the updated ticket classes
        eventService.updateTicketClasses(existingClasses);
        
        // Also update the event's capacity
        int totalSeats = vipQty + earlyBirdQty + standardQty;
        if (editingEvent != null) {
            editingEvent.setEventCapacity(totalSeats);
            editingEvent.setTicketClasses(existingClasses);
        }

        if(editingEvent != null) {
            eventService.updateEvent(editingEvent);
        }
    }

    private void clearForm() {
        eventNameField.setText("");
        locationField.setText("");
        seatsField.setText("");
        descriptionArea.setText("");
        vipQuantity.setText("");
        earlyBirdQuantity.setText("");
        standardQuantity.setText("");
        setDefaultDate();
    }

    private int parseTimeTo24Hour(String timeStr){
        String[] parts = timeStr.split(" ");
        String[] timeParts = parts[0].split(":");
        int hour = Integer.parseInt(timeParts[0]);
        String ampm = parts[1];
        
        if (ampm.equals("PM") && hour != 12) {
            hour += 12;
        } else if (ampm.equals("AM") && hour == 12) {
            hour = 0;
        }
        return hour;
    }
    
    public boolean isEditMode() {
        return isEditMode;
    }
    
    private void showAddSessionDialog() {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Add Session");
        dialog.setSize(450, 500);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = createSessionFormPanel(null);
        panel.putClientProperty("editingSession", null);

        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        
        dialog.setLayout(new BorderLayout());
        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        saveBtn.addActionListener(e -> {
            Session newSession = collectSessionData(panel);
            if (newSession != null) {
                tempSessions.add(newSession);
                sessionListModel.addElement(newSession.getTitle() + " - " + 
                    newSession.getStartTime().toLocalTime() + " to " + 
                    newSession.getEndTime().toLocalTime() + 
                    " (Room / Hall: " + newSession.getRoom() + ")");
                dialog.dispose();
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        dialog.setVisible(true);
    }

    private void showEditSessionDialog() {
        int selectedIndex = sessionList.getSelectedIndex();
        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(this, "Please select a session to edit!");
            return;
        }
        
        Session sessionToEdit = tempSessions.get(selectedIndex);
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Edit Session");
        dialog.setSize(450, 500);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = createSessionFormPanel(sessionToEdit);
        panel.putClientProperty("editingSession", sessionToEdit);
        
        JButton saveBtn = new JButton("Save Changes");
        JButton cancelBtn = new JButton("Cancel");
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        
        dialog.setLayout(new BorderLayout());
        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        saveBtn.addActionListener(e -> {
            Session updatedSession = collectSessionData(panel);
            if (updatedSession != null) {
                // CRITICAL: Ensure the ID and EventID are preserved
                updatedSession.setSessionId(sessionToEdit.getSessionId());
                updatedSession.setEventId(sessionToEdit.getEventId());
                
                tempSessions.set(selectedIndex, updatedSession);
                sessionListModel.set(selectedIndex, 
                    updatedSession.getTitle() + " - " + 
                    updatedSession.getStartTime().toLocalTime() + " to " + 
                    updatedSession.getEndTime().toLocalTime() + 
                    " (Room / Hall: " + updatedSession.getRoom() + ")");
                
                dialog.dispose();
                JOptionPane.showMessageDialog(AddEventPanel.this, "Session updated successfully!");
                
                // Debug: Verify the session in tempSessions
                System.out.println("After edit - Session in tempSessions: ID=" + tempSessions.get(selectedIndex).getSessionId());
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        dialog.setVisible(true);
    }
    
    private void removeSelectedSession() {
        int selectedIndex = sessionList.getSelectedIndex();
        if (selectedIndex != -1) {
            Session sessionToRemove = tempSessions.get(selectedIndex);
        
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to remove this session?",
                "Confirm Removal",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                // If it's an existing session (positive ID), we'll delete it later in saveEvent()
                // If it's a new session (ID = -1), we just remove it from tempSessions
                tempSessions.remove(selectedIndex);
                sessionListModel.remove(selectedIndex);
                
                // Note: The actual database deletion will happen in saveEvent() for existing sessions
            }
        }
    }

    private JPanel createSessionFormPanel(Session existingSession) {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        int row = 0;
        
        // Title
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Session Title:"), gbc);
        gbc.gridx = 1;
        JTextField titleField = new JTextField(20);
        if (existingSession != null) titleField.setText(existingSession.getTitle());
        panel.add(titleField, gbc);
        
        row++;
        // Start Time - REUSE createTimeSlots()
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Start Time:"), gbc);
        gbc.gridx = 1;

        // Get event time range from form
        String eventStartTimeStr = (String) startTimeCombo.getSelectedItem();
        String eventEndTimeStr = (String) endTimeCombo.getSelectedItem();
        String[] allTimeSlots = createTimeSlots();
        
        // Filter time slots within event range
        List<String> validTimeSlots = new ArrayList<>();
        if (eventStartTimeStr != null && eventEndTimeStr != null) {
            int eventStartHour = parseTimeTo24Hour(eventStartTimeStr);
            int eventEndHour = parseTimeTo24Hour(eventEndTimeStr);
            
            for (String slot : allTimeSlots) {
                int hour = parseTimeTo24Hour(slot);
                if (hour >= eventStartHour && hour <= eventEndHour) {
                    validTimeSlots.add(slot);
                }
            }
        } else {
            // If event times not set, show all slots
            validTimeSlots.addAll(java.util.Arrays.asList(allTimeSlots));
        }
        
        String[] timeSlots = validTimeSlots.toArray(new String[0]);
        JComboBox<String> startTimeCombo = new JComboBox<>(timeSlots);
        startTimeCombo.setPreferredSize(new Dimension(100, 30));
        if (existingSession != null) {
            // Convert session time to match combo box format
            String startTime = existingSession.getStartTime().toLocalTime().toString().substring(0, 5);
            String formattedTime = convertTo12HourFormat(startTime);
            // Check if the time is in available slots
            for (int i = 0; i < timeSlots.length; i++) {
                if (timeSlots[i].equals(formattedTime)) {
                    startTimeCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
        panel.add(startTimeCombo, gbc);
        
        row++;
        // End Time
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("End Time:"), gbc);
        gbc.gridx = 1;
        JComboBox<String> endTimeCombo = new JComboBox<>();
        endTimeCombo.setPreferredSize(new Dimension(100, 30));
        panel.add(endTimeCombo, gbc);
        
        // Add listener to update end time options when start time changes
        startTimeCombo.addActionListener(e -> {
            String selectedStartTime = (String) startTimeCombo.getSelectedItem();
            if (selectedStartTime == null) return;
            
            // Find the index of selected start time
            int startIndex = -1;
            for (int i = 0; i < timeSlots.length; i++) {
                if (timeSlots[i].equals(selectedStartTime)) {
                    startIndex = i;
                    break;
                }
            }
            
            if (startIndex == -1) return;
            
            // Create new array with times AFTER start time
            int endSlotCount = timeSlots.length - startIndex - 1;
            String[] endTimeSlots = new String[endSlotCount];
            for (int i = 0; i < endSlotCount; i++) {
                endTimeSlots[i] = timeSlots[startIndex + 1 + i];
            }
            
            String currentEndTime = (String) endTimeCombo.getSelectedItem();
            DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>(endTimeSlots);
            endTimeCombo.setModel(model);
            
            if (endTimeSlots.length > 0) {
                int defaultIndex = Math.min(1, endTimeSlots.length - 1);
                endTimeCombo.setSelectedIndex(defaultIndex);
            }
            
            if (currentEndTime != null) {
                for (int i = 0; i < endTimeSlots.length; i++) {
                    if (endTimeSlots[i].equals(currentEndTime)) {
                        endTimeCombo.setSelectedIndex(i);
                        break;
                    }
                }
            }
        });
        
        // Initialize end time options
        String defaultStartTime = (String) startTimeCombo.getSelectedItem();
        if (defaultStartTime != null) {
            int startIndex = -1;
            for (int i = 0; i < timeSlots.length; i++) {
                if (timeSlots[i].equals(defaultStartTime)) {
                    startIndex = i;
                    break;
                }
            }
            if (startIndex != -1) {
                int endSlotCount = timeSlots.length - startIndex - 1;
                String[] endTimeSlots = new String[endSlotCount];
                for (int i = 0; i < endSlotCount; i++) {
                    endTimeSlots[i] = timeSlots[startIndex + 1 + i];
                }
                DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>(endTimeSlots);
                endTimeCombo.setModel(model);
                if (endTimeSlots.length > 0) {
                    endTimeCombo.setSelectedIndex(0);
                }
            }
        }
        
        row++;
        // Room
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Room / Hall:"), gbc);
        gbc.gridx = 1;
        JTextField roomField = new JTextField(15);
        if (existingSession != null) roomField.setText(existingSession.getRoom());
        panel.add(roomField, gbc);
        
        row++;
        // Capacity
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Capacity:"), gbc);
        gbc.gridx = 1;
        JTextField capacityField = new JTextField(5);
        if (existingSession != null) capacityField.setText(String.valueOf(existingSession.getCapacity()));
        panel.add(capacityField, gbc);
        
        row++;
        // Speaker
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Speaker:"), gbc);
        gbc.gridx = 1;
        
        JComboBox<String> speakerCombo = new JComboBox<>();
        speakerCombo.addItem("-- Select Speaker --");
        
        List<Speaker> speakers = userManager.getAllSpeakers();
        List<Integer> speakerIdList = new ArrayList<>();
        speakerIdList.add(-1);
        
        for (Speaker speaker : speakers) {
            String displayText = speaker.getSpeakerId() + " - " + speaker.getUsername() + " (" + speaker.getExpertise() + ")";
            speakerCombo.addItem(displayText);
            speakerIdList.add(speaker.getSpeakerId());
        }
        
        if (existingSession != null && !existingSession.getSpeakerIds().isEmpty()) {
            int existingSpeakerId = existingSession.getSpeakerIds().get(0);
            for (int i = 0; i < speakerIdList.size(); i++) {
                if (speakerIdList.get(i) == existingSpeakerId) {
                    speakerCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
        
        speakerCombo.setPreferredSize(new Dimension(200, 30));
        panel.add(speakerCombo, gbc);
        
        row++;
        // Description
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        JTextArea descArea = new JTextArea(3, 20);
        descArea.setLineWrap(true);
        if (existingSession != null) descArea.setText(existingSession.getDescription());
        panel.add(new JScrollPane(descArea), gbc);
        
        // Store components
        panel.putClientProperty("titleField", titleField);
        panel.putClientProperty("startTimeCombo", startTimeCombo);
        panel.putClientProperty("endTimeCombo", endTimeCombo);
        panel.putClientProperty("roomField", roomField);
        panel.putClientProperty("capacityField", capacityField);
        panel.putClientProperty("speakerCombo", speakerCombo);
        panel.putClientProperty("speakerIdList", speakerIdList);
        panel.putClientProperty("descArea", descArea);
        
        return panel;
    }

    private String convertTo12HourFormat(String time24) {
        String[] parts = time24.split(":");
        int hour = Integer.parseInt(parts[0]);
        int minute = Integer.parseInt(parts[1]);
        String ampm = hour < 12 ? "AM" : "PM";
        int displayHour = hour % 12;
        if (displayHour == 0) displayHour = 12;
        return String.format("%d:%02d %s", displayHour, minute, ampm);
    }

    private boolean isValidText(String text) {
        if (text == null || text.isEmpty()) {
            return true; // Empty will be caught by other validation
        }
        // Allow letters, numbers, spaces, and basic punctuation: . , ! ? - ' & ( )
        return text.matches("^[a-zA-Z0-9\\s.,!?'&-]+$");
    }

    private boolean isValidDescription(String text) {
        if (text == null || text.isEmpty()) {
            return true; // Description is optional
        }
        // Allow letters, numbers, spaces, common punctuation, and newlines
        return text.matches("^[a-zA-Z0-9\\s.,!?'&\\-();:\"\\n\\r]+$");
    }

    private boolean isNumeric(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        return text.matches("\\d+");
    }

    private Session collectSessionData(JPanel panel) {
        String title = ((JTextField) panel.getClientProperty("titleField")).getText().trim();
        String room = ((JTextField) panel.getClientProperty("roomField")).getText().trim();
        
        String capacityText = ((JTextField) panel.getClientProperty("capacityField")).getText().trim();
        int capacity = 0;
        try {
            capacity = Integer.parseInt(capacityText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, 
                "❌ Please enter a valid number for capacity!",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        
        // Get speaker from combo box
        JComboBox<String> speakerCombo = (JComboBox<String>) panel.getClientProperty("speakerCombo");
        List<Integer> speakerIdList = (List<Integer>) panel.getClientProperty("speakerIdList");
        List<Integer> speakerIds = new ArrayList<>();
        
        int selectedIndex = speakerCombo.getSelectedIndex();
        if (selectedIndex > 0 && speakerIdList != null && selectedIndex < speakerIdList.size()) {
            int speakerId = speakerIdList.get(selectedIndex);
            speakerIds.add(speakerId);
        }
        
        String description = ((JTextArea) panel.getClientProperty("descArea")).getText().trim();

        // Get times
        JComboBox<String> startTimeCombo = (JComboBox<String>) panel.getClientProperty("startTimeCombo");
        JComboBox<String> endTimeCombo = (JComboBox<String>) panel.getClientProperty("endTimeCombo");
        
        String startTimeStr = (String) startTimeCombo.getSelectedItem();
        String endTimeStr = (String) endTimeCombo.getSelectedItem();
        
        int startHour = parseTimeTo24Hour(startTimeStr);
        int endHour = parseTimeTo24Hour(endTimeStr);
        
        // Get session date from form (use the event date from the form)
        int eventDay = Integer.parseInt((String) dayCombo.getSelectedItem());
        String eventMonthStr = (String) monthCombo.getSelectedItem();
        int eventYear = Integer.parseInt((String) yearCombo.getSelectedItem());

        // Convert month name to number
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", 
                        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        int eventMonth = 0;
        for (int i = 0; i < months.length; i++) {
            if (months[i].equals(eventMonthStr)) {
                eventMonth = i + 1;
                break;
            }
        }

        // Get event start and end times from form
        String eventStartTimeStr = (String) startTimeCombo.getSelectedItem();
        String eventEndTimeStr = (String) endTimeCombo.getSelectedItem();
        int eventStartHour = parseTimeTo24Hour(eventStartTimeStr);
        int eventEndHour = parseTimeTo24Hour(eventEndTimeStr);

        LocalDateTime eventStartDateTime = LocalDateTime.of(eventYear, eventMonth, eventDay, eventStartHour, 0);
        LocalDateTime eventEndDateTime = LocalDateTime.of(eventYear, eventMonth, eventDay, eventEndHour, 0);
        
        // Session times - use the same date as the event
        LocalDateTime startDateTime = LocalDateTime.of(eventYear, eventMonth, eventDay, startHour, 0);
        LocalDateTime endDateTime = LocalDateTime.of(eventYear, eventMonth, eventDay, endHour, 0);
            
        // ========== VALIDATION SECTION ==========

        // 1. Check if end time is after start time
        if (!endDateTime.isAfter(startDateTime)) {
            JOptionPane.showMessageDialog(null, 
                "❌ Session end time must be after start time!",
                "Invalid Session Time", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        // 2. Validate session against event time range (from form - works for both new and edit)
        // Check if session date is within event date range
        if (startDateTime.toLocalDate().isBefore(eventStartDateTime.toLocalDate()) || 
            startDateTime.toLocalDate().isAfter(eventEndDateTime.toLocalDate())) {
            JOptionPane.showMessageDialog(null, 
                String.format("❌ Session date must be between %s and %s!\n\n" +
                            "Event starts: %s\nEvent ends: %s",
                            eventStartDateTime.toLocalDate(), eventEndDateTime.toLocalDate(),
                            eventStartDateTime.toLocalDate(), eventEndDateTime.toLocalDate()),
                "Invalid Session Date", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        // Check if session starts before event starts
        if (startDateTime.isBefore(eventStartDateTime)) {
            JOptionPane.showMessageDialog(null, 
                String.format("❌ Session cannot start before the event!\n\n" +
                            "Event starts at: %s on %s\n" +
                            "Session starts at: %s on %s",
                            eventStartDateTime.toLocalTime(), eventStartDateTime.toLocalDate(),
                            startDateTime.toLocalTime(), startDateTime.toLocalDate()),
                "Invalid Session Time", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        // Check if session ends after event ends
        if (endDateTime.isAfter(eventEndDateTime)) {
            JOptionPane.showMessageDialog(null, 
                String.format("❌ Session cannot end after the event!\n\n" +
                            "Event ends at: %s on %s\n" +
                            "Session ends at: %s on %s",
                            eventEndDateTime.toLocalTime(), eventEndDateTime.toLocalDate(),
                            endDateTime.toLocalTime(), endDateTime.toLocalDate()),
                "Invalid Session Time", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        
        // 3. Check for overlapping sessions (excluding the current session being edited)
        Session currentEditingSession = (Session) panel.getClientProperty("editingSession");

        System.out.println("\n=== SPEAKER VALIDATION DEBUG ===");
        System.out.println("Current editing session ID: " + (currentEditingSession != null ? currentEditingSession.getSessionId() : "null"));
        System.out.println("New session title: " + title);
        System.out.println("New session time: " + startDateTime + " to " + endDateTime);
        System.out.println("New session speaker IDs: " + speakerIds);
        System.out.println("New session room: " + room);
        System.out.println("\nAll temp sessions:");
        for (int i = 0; i < tempSessions.size(); i++) {
            Session s = tempSessions.get(i);
            System.out.println("  [" + i + "] ID:" + s.getSessionId() + " | Title:" + s.getTitle() + " | Time:" + s.getStartTime() + "-" + s.getEndTime() + " | Speakers:" + s.getSpeakerIds() + " | Room:" + s.getRoom());
        }

        if (!speakerIds.isEmpty()) {
            for (int speakerId : speakerIds) {
                for (int i = 0; i < tempSessions.size(); i++) {
                    Session existing = tempSessions.get(i);

                    if (currentEditingSession != null && existing.getSessionId() == currentEditingSession.getSessionId()) {
                        System.out.println("  Skipping session being edited: " + existing.getTitle() + " (ID: " + existing.getSessionId() + ")");
                        continue;
                    }
                    
                    System.out.println("  Checking against: " + existing.getTitle() + " (ID: " + existing.getSessionId() + ")");
                    System.out.println("    Existing speakers: " + existing.getSpeakerIds());

                    // Check if this speaker is assigned to another session
                    if (existing.getSpeakerIds().contains(speakerId)) {
                        System.out.println("    Speaker found in this session!");
                        // Check if the sessions overlap in time
                        boolean timeOverlap = !(endDateTime.isBefore(existing.getStartTime()) || 
                                                startDateTime.isAfter(existing.getEndTime()));

                        System.out.println("    Time overlap: " + timeOverlap);
                        System.out.println("    New session: " + startDateTime + " to " + endDateTime);
                        System.out.println("    Existing: " + existing.getStartTime() + " to " + existing.getEndTime());                        

                        // Allow back-to-back sessions
                        if (endDateTime.equals(existing.getStartTime()) || startDateTime.equals(existing.getEndTime())) {
                            timeOverlap = false;
                        }
                        
                        if (timeOverlap) {
                            // Get speaker name for better error message
                            String speakerName = "Speaker " + speakerId;
                            List<Speaker> allSpeakers = userManager.getAllSpeakers();
                            for (Speaker sp : allSpeakers) {
                                if (sp.getSpeakerId() == speakerId) {
                                    speakerName = sp.getUsername();
                                    break;
                                }
                            }
                            
                            JOptionPane.showMessageDialog(null, 
                                String.format("❌ Speaker '%s' is already assigned to another session at the same time!\n\n" +
                                            "Conflicting Session: %s\n" +
                                            "Time: %s to %s\n\n" +
                                            "Please assign a different speaker or change the session time.",
                                            speakerName,
                                            existing.getTitle(),
                                            existing.getStartTime().toLocalTime(),
                                            existing.getEndTime().toLocalTime()),
                                "Speaker Conflict", JOptionPane.WARNING_MESSAGE);
                            return null;
                        }
                    }
                }
            }
    }

        for (int i = 0; i < tempSessions.size(); i++) {
            Session existing = tempSessions.get(i);
            
            // Skip if this is the session being edited
            if (currentEditingSession != null && existing.getSessionId() == currentEditingSession.getSessionId()) {
                continue;
            }
                        
            // Check if same room has overlapping sessions
            if (existing.getRoom().equalsIgnoreCase(room)) {
                boolean roomOverlap = !(endDateTime.isBefore(existing.getStartTime()) || 
                                        startDateTime.isAfter(existing.getEndTime()));
                
                if (endDateTime.equals(existing.getStartTime()) || startDateTime.equals(existing.getEndTime())) {
                    roomOverlap = false;  // Back-to-back sessions in same room are allowed
                }
                
                if (roomOverlap) {
                    JOptionPane.showMessageDialog(null, 
                        String.format("❌ Room '%s' is already booked for another session at this time!\n\n" +
                                    "Booked Session: %s\n" +
                                    "Time: %s to %s",
                                    room, existing.getTitle(),
                                    existing.getStartTime().toLocalTime(),
                                    existing.getEndTime().toLocalTime()),
                        "Room Conflict", JOptionPane.WARNING_MESSAGE);
                    return null;
                }
            }
        }
        
        // 4. Validate required fields
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(null, 
                "❌ Please enter a session title!",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        
        if (room.isEmpty()) {
            JOptionPane.showMessageDialog(null, 
                "❌ Please enter a room!",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        
        if (capacity <= 0) {
            JOptionPane.showMessageDialog(null, 
                "❌ Please enter a valid capacity (greater than 0)!",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        
        // 5. Validate speaker selection (optional but recommended)
        if (speakerIds.isEmpty()) {
            int confirm = JOptionPane.showConfirmDialog(null,
                "⚠️ No speaker selected for this session.\n\n" +
                "Do you want to continue without assigning a speaker?",
                "No Speaker Selected",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION) {
                return null;
            }
        }
        
        // Create and return the session
        int sessionId;
        if (currentEditingSession != null && currentEditingSession.getSessionId() > 0) {
            sessionId = currentEditingSession.getSessionId(); // Keep existing ID
        } else {
            // Generate a unique temporary negative ID for new sessions
            sessionId = tempSessionIdCounter--;
            System.out.println("collectSessionData: Creating new session with temp ID: " + sessionId);
        }
            
        Session newSession = new Session(
            sessionId, 0, title, description,
            startDateTime, endDateTime, room, capacity, 0,
            speakerIds, SessionStatus.SCHEDULED, null, null
        );

        return newSession;
    }

}