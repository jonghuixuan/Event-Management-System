package gui.panels;

import java.awt.*;
import javax.swing.*;
import java.util.List;

import gui.MainFrame;
import gui.components.DesignColour;
import gui.components.RoundedButton;
import service.EventManagementService;


public class AttendeeListPanel extends JPanel {
    
    private MainFrame mainFrame;
    private EventManagementService eventService;
    private int eventId;
    private String eventTitle;
    private JPanel listPanel;
    private JScrollPane scrollPane;
    private JLabel noAttendeesLabel;
    private JLabel loadingLabel;
    
    public AttendeeListPanel(MainFrame mainFrame, int eventId, String eventTitle) {
        this.mainFrame = mainFrame;
        this.eventService = mainFrame.getEventService();
        this.eventId = eventId;
        this.eventTitle = eventTitle;
        
        setLayout(new BorderLayout());
        setBackground(new Color(35, 35, 35));
        
        initUI();
        loadAttendees();
    }
    
    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(35, 35, 35));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        
        // Title
        JLabel title = new JLabel("Registered Attendees - " + eventTitle);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        mainPanel.add(title, BorderLayout.NORTH);
        
        // Loading label
        loadingLabel = new JLabel("Loading attendees...", SwingConstants.CENTER);
        loadingLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        loadingLabel.setForeground(Color.LIGHT_GRAY);
        loadingLabel.setVisible(false);
        
        // No attendees label
        noAttendeesLabel = new JLabel("No attendees registered for this event.", SwingConstants.CENTER);
        noAttendeesLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        noAttendeesLabel.setForeground(Color.LIGHT_GRAY);
        noAttendeesLabel.setVisible(false);
        
        // List panel
        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(new Color(35, 35, 35));
        
        scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(new Color(35, 35, 35));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(new Color(35, 35, 35));
        centerPanel.add(loadingLabel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(noAttendeesLabel, BorderLayout.SOUTH);
        
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        // Back button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(new Color(35, 35, 35));
        
        RoundedButton backBtn = new RoundedButton("← Back to Events");
        backBtn.setNormalBgColor(new Color(52, 152, 219));
        backBtn.setPreferredSize(new Dimension(150, 40));
        backBtn.addActionListener(e -> mainFrame.showUserManagementPanel());
        buttonPanel.add(backBtn);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void loadAttendees() {
        loadingLabel.setVisible(true);
        scrollPane.setVisible(false);
        noAttendeesLabel.setVisible(false);
        
        SwingWorker<List<String[]>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<String[]> doInBackground() {
                return eventService.getAttendeesForEvent(eventId);
            }
            
            @Override
            protected void done() {
                loadingLabel.setVisible(false);
                try {
                    List<String[]> attendees = get();
                    displayAttendees(attendees);
                } catch (Exception ex) {
                    ex.printStackTrace();
                    showNoAttendeesMessage("Error loading attendees: " + ex.getMessage());
                }
            }
        };
        
        worker.execute();
    }
    
    private void displayAttendees(List<String[]> attendees) {
        listPanel.removeAll();
    
        if (attendees == null || attendees.isEmpty()) {
            showNoAttendeesMessage("No attendees registered for this event.");
            return;
        }
        
        scrollPane.setVisible(true);
        noAttendeesLabel.setVisible(false);
        
        for (String[] attendee : attendees) {
            // attendee array: [userId, attendeeId, name, email, phone, ticketCount, ticketIds]
            String userId = attendee[0];
            String attendeeId = attendee[1];
            String name = attendee[2];
            String email = attendee[3];
            String phone = attendee[4];
            // Get ticket count for this attendee
            int ticketCount = eventService.getTicketsByAttendeeAndEvent(Integer.parseInt(attendeeId), eventId).size();
            
            listPanel.add(createAttendeeCard(attendeeId, name, email, phone, ticketCount));
            listPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }
        
        listPanel.revalidate();
        listPanel.repaint();
    }
    
    private JPanel createAttendeeCard(String attendeeId, String name, String email, String phone, int ticketCount) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(45, 45, 45));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 60)),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        card.setMaximumSize(new Dimension(2000, 130));
        
        // Left panel - info
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBackground(new Color(45, 45, 45));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        // Name with ticket count
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel nameLabel = new JLabel("👤 " + name + "  (" + ticketCount + " ticket" + (ticketCount > 1 ? "s" : "") + ")");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 16));
        nameLabel.setForeground(Color.WHITE);
        infoPanel.add(nameLabel, gbc);
        
        // Email
        gbc.gridy = 1;
        JLabel emailLabel = new JLabel("📧 " + email);
        emailLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        emailLabel.setForeground(Color.LIGHT_GRAY);
        infoPanel.add(emailLabel, gbc);
        
        // Phone
        gbc.gridy = 2;
        JLabel phoneLabel = new JLabel("📞 " + phone);
        phoneLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        phoneLabel.setForeground(Color.LIGHT_GRAY);
        infoPanel.add(phoneLabel, gbc);
        
        // Attendee ID
        gbc.gridy = 3;
        JLabel idLabel = new JLabel("🆔 ID: " + attendeeId);
        idLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        idLabel.setForeground(DesignColour.HEADER_GRAY);
        infoPanel.add(idLabel, gbc);
        
        card.add(infoPanel, BorderLayout.CENTER);
        
        // Right panel - delete button
        JPanel buttonPanel = new JPanel(new GridBagLayout());
        buttonPanel.setBackground(new Color(45, 45, 45));
        
        RoundedButton deleteBtn = new RoundedButton("Remove");
        deleteBtn.setNormalBgColor(new Color(231, 76, 60));
        deleteBtn.setSelectedBgColor(new Color(192, 57, 43));
        deleteBtn.setPreferredSize(new Dimension(100, 35));
        deleteBtn.addActionListener(e -> confirmDelete(attendeeId, name, ticketCount));
        buttonPanel.add(deleteBtn);
        
        card.add(buttonPanel, BorderLayout.EAST);
        
        return card;
    }
    
    private void confirmDelete(String attendeeId, String attendeeName, int ticketCount) {
        String message = ticketCount > 1 
            ? "Are you sure you want to remove " + attendeeName + " and cancel their " + ticketCount + " tickets?"
            : "Are you sure you want to remove " + attendeeName + " from this event?";
        
        int confirm = JOptionPane.showConfirmDialog(this,
            message,
            "Confirm Removal",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            deleteAttendee(attendeeId);
        }
    }
    
    private void deleteAttendee(String attendeeId) {
        int id = Integer.parseInt(attendeeId);
    
        // Confirm deletion with the user
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to remove this attendee?\n\n" +
            "This will cancel ALL their tickets and cannot be undone.",
            "Confirm Removal",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            // Use cancelRegistration instead of removeAttendeeFromEvent
            boolean success = eventService.cancelRegistration(id, eventId);
            
            if (success) {
                JOptionPane.showMessageDialog(this,
                    "✅ Attendee removed successfully!\n" +
                    "Ticket counts have been updated.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Refresh the UserManagementPanel to show updated ticket counts
                mainFrame.showUserManagementPanel();
            } else {
                JOptionPane.showMessageDialog(this,
                    "❌ Failed to remove attendee.\n" +
                    "They may have already checked in to the event.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void showNoAttendeesMessage(String message) {
        listPanel.removeAll();
        noAttendeesLabel.setText(message);
        noAttendeesLabel.setVisible(true);
        scrollPane.setVisible(false);
        listPanel.revalidate();
        listPanel.repaint();
    }
    
    public void refreshData() {
        loadAttendees();
    }
    
    // Inner class to hold attendee information with ticket count
    private class AttendeeInfo {
        int attendeeId;
        String name;
        String email;
        String phone;
        int ticketCount;
        List<String> seatNumbers;
        
        AttendeeInfo(int attendeeId, String name, String email, String phone, int ticketCount, List<String> seatNumbers) {
            this.attendeeId = attendeeId;
            this.name = name;
            this.email = email;
            this.phone = phone;
            this.ticketCount = ticketCount;
            this.seatNumbers = seatNumbers;
        }
    }
}