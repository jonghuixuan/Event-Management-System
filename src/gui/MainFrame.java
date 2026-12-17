package gui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

import gui.components.DesignColour;
import gui.panels.*;
import enums.Enums.UserRole;
import model.User;
import service.EventManagementService;
import service.UserManager; 

public class MainFrame extends JFrame {
    // Card Layout for panel switching
    private CardLayout cardLayout;
    private JPanel mainContentPanel;
    private EventsPanel eventsPanel;

    // Sidebar components
    protected JPanel sidePanel;
    protected JLabel logoutLabel;

    // Menu Labels
    private JLabel eventMgmtHeader, eventMgmtArrow;
    private JLabel addEventLbl, eventsListLbl, userMgmtHeader, updateProfileHeader, mySessionsLabel;
    private JLabel registrationMenuLbl; 
    private JLabel searchMenuLbl;
    private boolean isEventMenuOpen = false;

    private User currentUser;
    private UserManager userManager;
    private EventManagementService eventService;

    // Panel name constants
    public static final String LOGIN_PANEL = "login";
    public static final String ADD_EVENT_PANEL = "addEvent";
    public static final String EVENTS_PANEL = "events";
    public static final String EDIT_EVENT_PANEL = "editEvent";
    public static final String USER_MANAGEMENT_PANEL = "userManagement";
    public static final String PROFILE_PANEL = "profile";
    public static final String ORGANIZER_PANEL = "organizer";
    public static final String ATTENDEE_PANEL = "attendee";
    public static final String SEARCH_PANEL = "search";
    public static final String REGISTRATION_PANEL = "registration";
    public static final String ATTENDEE_LIST_PANEL = "attendeeList";
    public static final String SPEAKER_PANEL = "speaker";
    public static final String SPEAKER_SESSION_PANEL = "speakerSession";
    
    public MainFrame() {
        setTitle("Welcome to YAPP");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null);

        this.userManager = new UserManager();
        this.eventService = new EventManagementService();
        this.eventService.setUserManager(this.userManager);

        createSideBar();
        createContentArea();
        
        // Start with Login panel
        showLoginPanel();
    }

    public UserManager getUserManager(){
        return userManager;
    }

    public EventManagementService getEventService(){
        return eventService;
    }

    public JPanel getMainContentPanel() {
        return mainContentPanel;
    }

    public void showPanel(String panelName) {
        cardLayout.show(mainContentPanel, panelName);
    }

    // --- SIDEBAR ---
    private void createSideBar(){
        sidePanel = new JPanel(null);
        sidePanel.setBackground(new Color(15, 15, 15));
        sidePanel.setBounds(0, 0, 250, 2000);
        add(sidePanel);
    }

    private void createSideBarForRole(UserRole role){
        sidePanel.removeAll();  // Clear existing menu items
        
        // Common elements for all users (logo, profile, etc.)
        addCommonSidebarElements();
        
        JLabel menuHeader = new JLabel("MENU");
        menuHeader.setForeground(Color.WHITE);
        menuHeader.setFont(new Font("Arial", Font.PLAIN, 20));
        menuHeader.setBounds(25, 180, 100, 30);
        sidePanel.add(menuHeader);
        
        // Add role-specific menus
        switch (role) {
            case ORGANIZER:
                createOrganizerMenu();
                break;
            case ATTENDEE:
                createAttendeeMenu();
                break;
            case SPEAKER:
                createSpeakerMenu();
                break;
            default:
                createOrganizerMenu();
        }
        
        // Add logout button (common for all)
        addLogoutButton();
        addMenuListeners(role);
        
        sidePanel.revalidate();
        sidePanel.repaint();
    }
    private void addMenuListeners(UserRole role) {
        // Add Update Profile listener
        if (updateProfileHeader != null) {
            System.out.println("Adding Update Profile listener to: " + updateProfileHeader.getText());
            for (MouseListener ml : updateProfileHeader.getMouseListeners()) {
                updateProfileHeader.removeMouseListener(ml);
            }
            updateProfileHeader.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    System.out.println(">>> UPDATE PROFILE CLICKED! <<<");
                    showProfilePanel();
                }
            });
        }
        
        // Add other listeners similarly
        if (eventsListLbl != null) {
            for (MouseListener ml : eventsListLbl.getMouseListeners()) {
                eventsListLbl.removeMouseListener(ml);
            }
            eventsListLbl.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) { showEventsPanel(); }
            });
        }
        
        if (addEventLbl != null) {
            for (MouseListener ml : addEventLbl.getMouseListeners()) {
                addEventLbl.removeMouseListener(ml);
            }
            addEventLbl.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) { showAddEventPanel(); }
            });
        }
        
        if (userMgmtHeader != null) {
            for (MouseListener ml : userMgmtHeader.getMouseListeners()) {
                userMgmtHeader.removeMouseListener(ml);
            }
            userMgmtHeader.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) { showUserManagementPanel(); }
            });
        }
    }

    private void addCommonSidebarElements() {
        JLabel logo = new JLabel("YAPP");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Arial", Font.BOLD, 42));
        logo.setBounds(25, 30, 200, 50);
        sidePanel.add(logo);

        // Profile Circle
        JPanel sideCircle = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(211, 211, 211));
                g2.fillOval(0, 0, 45, 45);
            }
        };
        sideCircle.setBounds(25, 110, 45, 45);
        sidePanel.add(sideCircle);

        String userName = (currentUser != null) ? currentUser.getUsername() : "User";
        JLabel nameLabel = new JLabel(userName);
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        nameLabel.setBounds(85, 120, 150, 25);
        sidePanel.add(nameLabel);
    }

    private void createOrganizerMenu(){
        // --- DYNAMIC DROPDOWN MENU ---
        eventMgmtHeader = new JLabel("Event Management");
        eventMgmtHeader.setForeground(Color.WHITE);
        eventMgmtHeader.setFont(new Font("Arial", Font.PLAIN, 14));
        eventMgmtHeader.setBounds(45, 220, 130, 30);
        eventMgmtHeader.setCursor(new Cursor(Cursor.HAND_CURSOR));
        sidePanel.add(eventMgmtHeader);

        eventMgmtArrow = new JLabel(">");
        eventMgmtArrow.setForeground(Color.WHITE);
        eventMgmtArrow.setFont(new Font("Arial", Font.PLAIN, 16));
        eventMgmtArrow.setBounds(175, 220, 25, 30);
        eventMgmtArrow.setCursor(new Cursor(Cursor.HAND_CURSOR));
        sidePanel.add(eventMgmtArrow);

        addEventLbl = new JLabel(" Add Event");
        addEventLbl.setForeground(Color.LIGHT_GRAY);
        addEventLbl.setFont(new Font("Arial", Font.PLAIN, 13));
        addEventLbl.setVisible(false);
        addEventLbl.setCursor(new Cursor(Cursor.HAND_CURSOR));
        sidePanel.add(addEventLbl);

        eventsListLbl = new JLabel(" Events");
        eventsListLbl.setForeground(Color.LIGHT_GRAY);
        eventsListLbl.setFont(new Font("Arial", Font.PLAIN, 13));
        eventsListLbl.setVisible(false);
        eventsListLbl.setCursor(new Cursor(Cursor.HAND_CURSOR));
        sidePanel.add(eventsListLbl);

        userMgmtHeader = new JLabel("User Management");
        userMgmtHeader.setForeground(Color.WHITE);
        userMgmtHeader.setFont(new Font("Arial", Font.PLAIN, 14));
        userMgmtHeader.setBounds(45, 255, 180, 30);
        userMgmtHeader.setCursor(new Cursor(Cursor.HAND_CURSOR));
        sidePanel.add(userMgmtHeader);

        updateProfileHeader = new JLabel("Update Profile");
        updateProfileHeader.setForeground(Color.WHITE);
        updateProfileHeader.setFont(new Font("Arial", Font.PLAIN, 14));
        updateProfileHeader.setBounds(45, 290, 180, 30);
        updateProfileHeader.setCursor(new Cursor(Cursor.HAND_CURSOR));
        sidePanel.add(updateProfileHeader);

        // --- CLICK LISTENERS ---

        MouseAdapter toggleMenu = new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { toggleEventMenu(); }
        };
        eventMgmtHeader.addMouseListener(toggleMenu);
        eventMgmtArrow.addMouseListener(toggleMenu);

        eventsListLbl.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { showEventsPanel(); }
        });

        addEventLbl.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { showAddEventPanel(); }
        });

        userMgmtHeader.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { showUserManagementPanel(); }
        });

        updateProfileHeader.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { showProfilePanel();}
        });

        if (logoutLabel != null) {
            logoutLabel.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    int confirm = JOptionPane.showConfirmDialog(MainFrame.this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
                    if(confirm == JOptionPane.YES_OPTION){
                        showLoginPanel();
                    }
                }
            });
        }
        add(sidePanel);
    }

    private void createAttendeeMenu(){
        // 🔍 Search Link
        JLabel searchLink = createNavLink("🔍  Search", 230);
        searchLink.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                showSearchPanel();
            }
        });
        searchMenuLbl = searchLink;
        
        // My Registration Link
        JLabel registrationLink = createNavLink("My Registration", 270);
        registrationLink.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                showRegistrationPanel();
            }
        });
        registrationMenuLbl = registrationLink;
        
        // Update Profile Link
        JLabel updateProfileLink = createNavLink("Update Profile", 310);
        updateProfileLink.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                showProfilePanel();
            }
        });
        updateProfileHeader = updateProfileLink;
    }

    // Helper method to create navigation links
    private JLabel createNavLink(String text, int y) {
        JLabel link = new JLabel(text);
        link.setForeground(Color.WHITE);
        link.setFont(new Font("Arial", Font.PLAIN, 14));
        link.setBounds(45, y, 150, 30);
        link.setCursor(new Cursor(Cursor.HAND_CURSOR));
        sidePanel.add(link);
        return link;
    }

    private void createSpeakerMenu(){
        int startY = 220;
        int spacing = 40;
        
        // My Sessions Link
        JLabel mySessionsLink = createNavLink("🎤 My Sessions", startY);
        mySessionsLink.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                showMySessions();  // This will show the MySessionsPanel
            }
        });
        mySessionsLabel = mySessionsLink; 
        
        // Update Profile Link
        JLabel updateProfileLink = createNavLink("Update Profile", startY + spacing);
        updateProfileLink.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                showProfilePanel();
            }
        });
        
        updateProfileHeader = updateProfileLink;
    }

    private void addLogoutButton(){
        logoutLabel = new JLabel("Log Out");
        logoutLabel.setForeground(Color.WHITE);
        logoutLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        logoutLabel.setBounds(80, 600, 100, 30);
        logoutLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        sidePanel.add(logoutLabel);
        logoutLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int confirm = JOptionPane.showConfirmDialog(MainFrame.this, 
                    "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    showLoginPanel();
                }
            }
        });
    }

    private void createContentArea(){
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(new Color(30,30,30));

        // Store reference to EventsPanel
        eventsPanel = new EventsPanel(this);

        // Add ALL panels to CardLayout
        mainContentPanel.add(new LoginPanel(this), LOGIN_PANEL);
        mainContentPanel.add(new AddEventPanel(this), ADD_EVENT_PANEL);
        mainContentPanel.add(eventsPanel, EVENTS_PANEL);
        mainContentPanel.add(new UserManagementPanel(this), USER_MANAGEMENT_PANEL);
        mainContentPanel.add(new OrganizerPanel(this), ORGANIZER_PANEL);
        mainContentPanel.add(new AttendeePanel(this), ATTENDEE_PANEL);
        mainContentPanel.add(new SearchPanel(this), SEARCH_PANEL);
        mainContentPanel.add(new RegistrationPanel(this), REGISTRATION_PANEL);
        mainContentPanel.add(new SpeakerPanel(this), SPEAKER_PANEL);
        mainContentPanel.add(new SpeakerSessionsPanel(this), SPEAKER_SESSION_PANEL);

        add(mainContentPanel);
        
        // Handle resize
        this.addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent e) {
                if (logoutLabel != null) {
                    logoutLabel.setBounds(65, getHeight() - 100, 100, 30);
                }
                // Dynamic bounds based on sidebar visibility
                if (sidePanel.isVisible()) {
                    mainContentPanel.setBounds(250, 0, getWidth() - 250, getHeight());
                } else {
                    mainContentPanel.setBounds(0, 0, getWidth(), getHeight());
                }
                mainContentPanel.revalidate();
            }
        });
    }

    public EventsPanel getEventsPanel(){
        return eventsPanel;
    }

    // --- NAVIGATION METHODS ---
    public void showLoginPanel(){
        cardLayout.show(mainContentPanel, LOGIN_PANEL);
        setTitle("Login/Sign Up");
        sidePanel.setVisible(false);

        mainContentPanel.setBounds(0, 0, getWidth(), getHeight());
        mainContentPanel.revalidate();
    }

    public void showEventsPanel(){
        cardLayout.show(mainContentPanel, EVENTS_PANEL);
        setTitle("Events");
        forceOpenEventMenu();
        highlightEventsMenu();
        sidePanel.setVisible(true);
        mainContentPanel.setBounds(250, 0, getWidth() - 250, getHeight());
        mainContentPanel.revalidate();
        
        // Refresh events data when showing the panel
        if (eventsPanel != null) {
            eventsPanel.refreshEvents();
        }
    }

    public void showAddEventPanel(){
        cardLayout.show(mainContentPanel, ADD_EVENT_PANEL);
        setTitle("Add Event");
        forceOpenEventMenu();
        highlightAddEventMenu();
        sidePanel.setVisible(true);
    }

    public void showUserManagementPanel(){
        cardLayout.show(mainContentPanel, USER_MANAGEMENT_PANEL);
        setTitle("User Management");
        highlightUserManagementMenu();
        sidePanel.setVisible(true);

        // Refresh user management data
        Component[] components = mainContentPanel.getComponents();
        for (Component comp : components) {
            if (comp instanceof UserManagementPanel) {
                ((UserManagementPanel) comp).refreshData();
                break;
            }
        }
    }

    public void showProfilePanel(){
        System.out.println("=== SHOW PROFILE PANEL ===");
        System.out.println("Current user: " + (currentUser != null ? currentUser.getUsername() : "null"));
        highlightProfileMenu();
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "Please login first!", "Error", JOptionPane.ERROR_MESSAGE);
            showLoginPanel();
            return;
        }
        
        // Remove old ProfilePanel if exists
        for (int i = 0; i < mainContentPanel.getComponentCount(); i++) {
            Component comp = mainContentPanel.getComponent(i);
            if (comp instanceof ProfilePanel) {
                mainContentPanel.remove(comp);
                System.out.println("Removed old ProfilePanel");
                break;
            }
        }
        
        // Create and add new ProfilePanel
        ProfilePanel profilePanel = new ProfilePanel(this);
        mainContentPanel.add(profilePanel, PROFILE_PANEL);
        
        // Show the panel
        cardLayout.show(mainContentPanel, PROFILE_PANEL);
        setTitle("Update Profile");
        highlightProfileMenu();
        sidePanel.setVisible(true);
        
        mainContentPanel.revalidate();
        mainContentPanel.repaint();
        
        System.out.println("ProfilePanel should now be visible");
    }

    public void showSearchPanel() {
        cardLayout.show(mainContentPanel, SEARCH_PANEL);
        setTitle("Search Events");
        sidePanel.setVisible(true);
        highlightSearchMenu();
            
        // Refresh search data
        Component[] components = mainContentPanel.getComponents();
        for (Component comp : components) {
            if (comp instanceof SearchPanel) {
                ((SearchPanel) comp).refreshData();
                break;
            }
        }
    }    

    public void showRegistrationPanel() {
        cardLayout.show(mainContentPanel, REGISTRATION_PANEL);
        setTitle("My Registration");
        sidePanel.setVisible(true);
        highlightRegistrationMenu();

        // Refresh registration data
        Component[] components = mainContentPanel.getComponents();
        for (Component comp : components) {
            if (comp instanceof RegistrationPanel) {
                ((RegistrationPanel) comp).refreshData();
                break;
            }
        }
        // Also refresh events panel to update ticket counts when returning
        if (eventsPanel != null) {
            eventsPanel.refreshEvents();
        }
    }
    
    public void showMySessions() {
        cardLayout.show(mainContentPanel, SPEAKER_SESSION_PANEL);
        setTitle("My Sessions");
        sidePanel.setVisible(true);
        highlightMySessionsMenu();
        
        // Refresh session data
        refreshSpeakerSessions();
        
        mainContentPanel.revalidate();
        mainContentPanel.repaint();
    }

    // --- ROLE BASED NAVIGATION ---
    public void showOrganizerPanel(){
        cardLayout.show(mainContentPanel, ORGANIZER_PANEL);
        setTitle("Organizer Dashboard");
        sidePanel.setVisible(true);
        createSideBarForRole(UserRole.ORGANIZER);
        // Refresh events data
        if (eventsPanel != null) {
            eventsPanel.refreshEvents();
        }
    }

    public void showAttendeePanel(){
        cardLayout.show(mainContentPanel, ATTENDEE_PANEL);
        setTitle("Attendee Dashboard");
        sidePanel.setVisible(true);
        createSideBarForRole(UserRole.ATTENDEE);
        // Refresh attendee data
        Component[] components = mainContentPanel.getComponents();
        for (Component comp : components) {
            if (comp instanceof AttendeePanel) {
                ((AttendeePanel) comp).refreshData();
                break;
            }
        }
    }

    public void showAttendeeListPanel(int eventId, String eventTitle){
        // Create a new instance with the event data
        AttendeeListPanel attendeeListPanel = new AttendeeListPanel(this, eventId, eventTitle);
        // Add or replace the panel in CardLayout
        mainContentPanel.add(attendeeListPanel, ATTENDEE_LIST_PANEL);
        cardLayout.show(mainContentPanel, ATTENDEE_LIST_PANEL);
        setTitle("Registered Attendees - " + eventTitle);
        sidePanel.setVisible(true);
    }

    public void showSpeakerPanel(){
        cardLayout.show(mainContentPanel, SPEAKER_PANEL);
        setTitle("Speaker Dashboard");
        sidePanel.setVisible(true);
        createSideBarForRole(UserRole.SPEAKER);
        // Refresh speaker data
        Component[] components = mainContentPanel.getComponents();
        for (Component comp : components) {
            if (comp instanceof SpeakerPanel) {
                ((SpeakerPanel) comp).refreshData();
                break;
            }
        }
    }

    // In MainFrame.java
    public void refreshSpeakerSessions() {
        for (Component comp : mainContentPanel.getComponents()) {
            if (comp instanceof SpeakerSessionsPanel) {
                SpeakerSessionsPanel speakerPanel = (SpeakerSessionsPanel) comp;
                speakerPanel.refreshData();  // Call refreshData() to reload sessions
                System.out.println("✅ SpeakerSessionsPanel refreshed");
                break;
            }
        }
        
        // Also refresh the current panel if it's the speaker sessions panel
        refreshCurrentPanel();
    }

    // --- HELPER METHODS ---
    public void forceOpenEventMenu() {
        if (!isEventMenuOpen) { toggleEventMenu(); }
    }

    private void toggleEventMenu() {
        isEventMenuOpen = !isEventMenuOpen;
        if (isEventMenuOpen) {
            eventMgmtArrow.setText("⌄");
            eventMgmtArrow.setFont(new Font("Arial", Font.BOLD, 18));
            eventMgmtArrow.setBounds(175, 215, 25, 30);
            addEventLbl.setBounds(60, 245, 130, 30);
            addEventLbl.setVisible(true);
            eventsListLbl.setBounds(60, 265, 130, 30);
            eventsListLbl.setVisible(true);
            userMgmtHeader.setBounds(45, 295, 180, 30);
            updateProfileHeader.setBounds(45, 330, 180, 30);
        } else {
            eventMgmtArrow.setText(">");
            eventMgmtArrow.setFont(new Font("Arial", Font.PLAIN, 16));
            eventMgmtArrow.setBounds(175, 220, 25, 30);
            addEventLbl.setVisible(false);
            eventsListLbl.setVisible(false);
            userMgmtHeader.setBounds(45, 255, 180, 30);
            updateProfileHeader.setBounds(45, 290, 180, 30);
        }
        sidePanel.repaint();
    }

    public void refreshCurrentPanel() {
        Component currentPanel = null;
        for (Component comp : mainContentPanel.getComponents()) {
            if (comp.isVisible()) {
                currentPanel = comp;
                break;
            }
        }
        
        if (currentPanel instanceof SpeakerSessionsPanel) {
            ((SpeakerSessionsPanel) currentPanel).refreshData();
        }
    }

    // --- MENU HIGHLIGHT METHODS ---
    public void highlightEventsMenu(){
        resetMenuHighlights();
        if(eventsListLbl != null){
            eventsListLbl.setOpaque(true);
            eventsListLbl.setBackground(DesignColour.HEADER_GRAY);
            eventsListLbl.setForeground(Color.BLACK);
        }
    }

    public void highlightAddEventMenu(){
        resetMenuHighlights();
        if(addEventLbl != null){
            addEventLbl.setOpaque(true);
            addEventLbl.setBackground(DesignColour.HEADER_GRAY);
            addEventLbl.setForeground(Color.BLACK);
        }
    }

    public void highlightUserManagementMenu() {
        resetMenuHighlights();
        if (userMgmtHeader != null) {
            userMgmtHeader.setOpaque(true);
            userMgmtHeader.setBackground(DesignColour.HEADER_GRAY);
            userMgmtHeader.setForeground(Color.BLACK);
        }
    }

    public void highlightProfileMenu() {
        resetMenuHighlights();
        if (updateProfileHeader != null) {
            updateProfileHeader.setOpaque(true);
            updateProfileHeader.setBackground(DesignColour.HEADER_GRAY);
            updateProfileHeader.setForeground(Color.BLACK);
        }
    }

    public void highlightRegistrationMenu() {
        resetMenuHighlights();
        // You'll need to add a registration menu label
        if (registrationMenuLbl != null) {
            registrationMenuLbl.setOpaque(true);
            registrationMenuLbl.setBackground(DesignColour.HEADER_GRAY);
            registrationMenuLbl.setForeground(Color.BLACK);
        }
    }

    private void highlightSearchMenu() {
        resetMenuHighlights();
        if(searchMenuLbl != null) {
            searchMenuLbl.setOpaque(true);
            searchMenuLbl.setBackground(DesignColour.HEADER_GRAY);
            searchMenuLbl.setForeground(Color.BLACK);
        }
    }

    private void highlightMySessionsMenu() {
        resetMenuHighlights();
        // You'll need to add a my sessions menu label
        if (mySessionsLabel != null) {
            mySessionsLabel.setOpaque(true);
            mySessionsLabel.setBackground(DesignColour.HEADER_GRAY);
            mySessionsLabel.setForeground(Color.BLACK);
        }
    }

    private void resetMenuHighlights() {
        // Reset JLabel menu items
        if (addEventLbl != null) {
            addEventLbl.setOpaque(false);
            addEventLbl.setForeground(Color.LIGHT_GRAY);
        }
        if (eventsListLbl != null) {
            eventsListLbl.setOpaque(false);
            eventsListLbl.setForeground(Color.LIGHT_GRAY);
        }
        if (userMgmtHeader != null) {
            userMgmtHeader.setOpaque(false);
            userMgmtHeader.setForeground(Color.WHITE);
        }
        if (updateProfileHeader != null) {
            updateProfileHeader.setOpaque(false);
            updateProfileHeader.setForeground(Color.WHITE);
        }
        if (registrationMenuLbl != null) {  
            registrationMenuLbl.setOpaque(false);
            registrationMenuLbl.setForeground(Color.WHITE);
        }
        if (searchMenuLbl != null) {
            searchMenuLbl.setOpaque(false);
            searchMenuLbl.setForeground(Color.WHITE);
        }
        if (mySessionsLabel != null) {
            mySessionsLabel.setOpaque(false);
            mySessionsLabel.setForeground(Color.WHITE);
        }
    }

    // --- GETTER METHODS ---
    public JLabel getAddEventLbl() { return addEventLbl; }
    public JLabel getEventsListLbl(){ return eventsListLbl; }
    public JLabel getUserManagementLbl(){ return userMgmtHeader; }
    public JLabel getUpdateProfileLbl(){ return updateProfileHeader; } 

    public void setCurrentUser(User user) { 
        System.out.println("=== SETTING CURRENT USER ===");
        System.out.println("User: " + (user != null ? user.getUsername() : "null"));
        this.currentUser = user; 
}

    public User getCurrentUser() { 
        System.out.println("=== GETTING CURRENT USER ===");
        System.out.println("Returning: " + (currentUser != null ? currentUser.getUsername() : "null"));
        return currentUser; 
    }

    public static void main(String[] args){
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}