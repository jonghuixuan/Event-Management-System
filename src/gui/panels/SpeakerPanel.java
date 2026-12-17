package gui.panels;

import java.awt.*;
import javax.swing.*;

import gui.MainFrame;
import gui.components.DesignColour;

public class SpeakerPanel extends JPanel {
   
    private MainFrame mainFrame;
   
    public SpeakerPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout());
        setBackground(DesignColour.SIDEBAR_BLACK);

        // Create dashboard content
        createDashboardContent();
    }
    
    private void createDashboardContent(){
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(new Color(30,30,30));

        // Welcome message
        JLabel welcomeTxt = new JLabel("WELCOME, SPEAKER!");
        welcomeTxt.setForeground(DesignColour.TEXT_WHITE);
        welcomeTxt.setFont(new Font("Arial", Font.BOLD, 50));

        // Subtitle
        JLabel subtitle = new JLabel("Manage your speaking sessions and profile");
        subtitle.setForeground(DesignColour.TEXT_WHITE);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(20, 20, 20, 20);
        content.add(welcomeTxt, gbc);
        
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 20, 20, 20);
        content.add(subtitle, gbc);

        add(content, BorderLayout.CENTER);
    }
    
    public void refreshData() {
        // Refresh dashboard data if needed
        System.out.println("Speaker dashboard refreshed");
    }
}