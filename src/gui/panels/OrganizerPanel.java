package gui.panels;

import java.awt.*;

import javax.swing.*;

import gui.MainFrame;
import gui.components.DesignColour;

public class OrganizerPanel extends JPanel {
   
    private MainFrame mainFrame;
   
    public OrganizerPanel(MainFrame mainFrame) {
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
        JLabel welcomeTxt = new JLabel("WELCOME, ORGANIZER!");
        welcomeTxt.setForeground(DesignColour.TEXT_WHITE);
        welcomeTxt.setFont(new Font("Arial", Font.BOLD, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(20, 20,20,20);
        content.add(welcomeTxt, gbc);

        add(content, BorderLayout.CENTER);
    }
    
}