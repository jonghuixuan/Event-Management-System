package gui.panels;

import java.awt.*;
import javax.swing.*;

import gui.MainFrame;
import gui.components.DesignColour;
import model.User;

public class AttendeePanel extends JPanel {

    private MainFrame mainFrame;
    private User currentUser;
    
    // Components
    private JLabel welcomeMsg;
    private JLabel nameLabel;
    private JPanel profileCircle;
    private JLabel subtitle;
    
    public AttendeePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        
        setLayout(new BorderLayout());
        setBackground(DesignColour.BG_DARK);
        
        initWelcomeMessage();
    }
    
    private void initWelcomeMessage() {
        User currentUser = mainFrame.getCurrentUser();
        String userName = (currentUser != null) ? currentUser.getUsername() : "Attendee";
        
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        
        welcomeMsg = new JLabel("WELCOME, " + userName.toUpperCase() + "!", SwingConstants.CENTER);
        welcomeMsg.setFont(new Font("Arial", Font.BOLD, 50));
        welcomeMsg.setForeground(DesignColour.TEXT_WHITE);
        
        centerPanel.add(welcomeMsg);
        add(centerPanel, BorderLayout.CENTER);
        
        // Add a subtitle
        subtitle = new JLabel("Browse and purchase tickets for upcoming events");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 18));
        subtitle.setForeground(DesignColour.TEXT_WHITE);
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        
        JPanel bottomPanel = new JPanel(new GridBagLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.add(subtitle);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    // Method to refresh data when panel is shown
    public void refreshData() {
        User currentUser = mainFrame.getCurrentUser();
        String userName = (currentUser != null) ? currentUser.getUsername() : "Attendee";
        welcomeMsg.setText("WELCOME, " + userName.toUpperCase() + "!");
        System.out.println("Attendee dashboard refreshed");
    }
}