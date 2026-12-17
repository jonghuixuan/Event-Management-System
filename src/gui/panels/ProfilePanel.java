package gui.panels;

import java.awt.*;
import javax.swing.*;

import gui.MainFrame;
import gui.components.*;
import service.UserManager;
import model.User;
import model.Organizer;
import model.Attendee;
import model.Speaker;

public class ProfilePanel extends JPanel {
    
    private MainFrame mainFrame;
    private UserManager userManager;
    private User currentUser;

    // Form fields
    private JTextField usernameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JComboBox<String> genderCombo;
    private JTextField companyField; // For organizers
    private JTextArea bioArea; // For speakers 
    private JLabel userIdLabel;
    private JLabel roleLabel;
    private JLabel roleSpecificLabel;
    private JLabel companyLabel;
    private JLabel bioLabel;

    private JPanel formContainer;
    private RoundedButton updateBtn;
    private RoundedButton cancelBtn;

    public ProfilePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.userManager = mainFrame.getUserManager();

        setLayout(new GridBagLayout());
        setBackground(DesignColour.BG_DARK);
        
        mainFrame.highlightProfileMenu();

        createForm();
        refreshData();
    }

    public void refreshData() {
        System.out.println("=== REFRESHING PROFILE DATA ===");
        this.currentUser = mainFrame.getCurrentUser();
        
        if (currentUser == null) {
            System.out.println("ERROR: No user logged in!");
            return;
        }
        
        System.out.println("Loading profile for: " + currentUser.getUsername());
        
        // Display User ID
        if (userIdLabel != null) {
            userIdLabel.setText(String.valueOf(currentUser.getId()));
        }
        
        // Display Role
        if (roleLabel != null) {
            roleLabel.setText(currentUser.getRole().getDisplayName());
        }
        
        // Load username
        if (usernameField != null) {
            usernameField.setText(currentUser.getUsername());
        }
        
        // Load email and phone (if available)
        if (emailField != null) {
            String email = currentUser.getEmail();
            emailField.setText(email != null && !email.isEmpty() ? email : "");
        }
        if (phoneField != null) {
            String phone = currentUser.getPhone();
            phoneField.setText(phone != null && !phone.isEmpty() ? phone : "");
        }

        // Load gender
        if (genderCombo != null) {
            String gender = currentUser.getGender();
            if (gender != null && !gender.isEmpty()) {
                genderCombo.setSelectedItem(gender);
            } else {
                genderCombo.setSelectedItem("Prefer not to say");
            }
        }

        resetRoleSpecificFields();
        
        // Show role-specific fields
        if (currentUser instanceof Organizer) {
            showOrganizerFields();
            adjusstButtonPosition(720);
        } else if (currentUser instanceof Speaker) {
            showSpeakerFields();
            adjusstButtonPosition(730);
        } else {
            showAttendeeFields();
            adjusstButtonPosition(680);
        }
        
        // Force refresh
        revalidate();
        repaint();
        
        System.out.println("Profile loaded successfully!");
    }

    private void adjusstButtonPosition(int yPosition) {
        if (updateBtn != null && cancelBtn != null) {
            updateBtn.setBounds(100, yPosition, 120, 40);
            cancelBtn.setBounds(240, yPosition, 120, 40);
        }
        
        // Adjust container height
        if (formContainer != null) {
            if (currentUser instanceof Organizer) {
                formContainer.setPreferredSize(new Dimension(600, 850));
            } else if (currentUser instanceof Speaker) {
                formContainer.setPreferredSize(new Dimension(600, 920));
            } else {
                formContainer.setPreferredSize(new Dimension(600, 800));
            }
        }
    }

    private void createForm() {
        // Main container that will be scrolled
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(DesignColour.BG_DARK);
        
        // ✅ FORCE a preferred size larger than the viewport
        mainPanel.setPreferredSize(new Dimension(600, 950));
        mainPanel.setMinimumSize(new Dimension(600, 950));
        
        // The 'container' for the form
        formContainer = new JPanel(null);
        formContainer.setPreferredSize(new Dimension(600, 900));  // Match mainPanel
        formContainer.setOpaque(false);

        JPanel profileCircle = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(211, 211, 211));
                g2.fillOval(0, 0, 120, 120);
            }
        };
        profileCircle.setBounds(245, 30, 120, 120);
        profileCircle.setOpaque(false);
        formContainer.add(profileCircle);

        int y = 180;
        int rowHeight = 55;

        // User ID (read-only)
        JLabel idLabel = new JLabel("User ID:");
        idLabel.setForeground(DesignColour.TEXT_WHITE);
        idLabel.setBounds(100, y, 100, 20);
        formContainer.add(idLabel);
        
        userIdLabel = new JLabel();
        userIdLabel.setForeground(DesignColour.TEXT_WHITE);
        userIdLabel.setBounds(200, y, 200, 20);
        formContainer.add(userIdLabel);
        
        y += rowHeight;

        // Role (read-only)
        JLabel roleTitleLabel = new JLabel("Role:");
        roleTitleLabel.setForeground(DesignColour.TEXT_WHITE);
        roleTitleLabel.setBounds(100, y, 100, 20);
        formContainer.add(roleTitleLabel);
        
        roleLabel = new JLabel();
        roleLabel.setForeground(DesignColour.TEXT_WHITE);
        roleLabel.setBounds(200, y, 200, 20);
        formContainer.add(roleLabel);
        
        y += rowHeight;

        // Username
        JLabel usernameLabel = new JLabel("Username *");
        usernameLabel.setForeground(DesignColour.TEXT_WHITE);
        usernameLabel.setBounds(100, y, 150, 20);
        formContainer.add(usernameLabel);
        
        usernameField = new JTextField();
        usernameField.setBounds(100, y + 25, 400, 35);
        DesignColour.styleField(usernameField);
        formContainer.add(usernameField);
        
        y += rowHeight + 10;

        // Email
        JLabel emailLabel = new JLabel("Email");
        emailLabel.setForeground(DesignColour.TEXT_WHITE);
        emailLabel.setBounds(100, y, 150, 20);
        formContainer.add(emailLabel);
        
        emailField = new JTextField();
        emailField.setBounds(100, y + 25, 400, 35);
        DesignColour.styleField(emailField);
        formContainer.add(emailField);
        
        y += rowHeight + 10;

        // Phone Number
        JLabel phoneLabel = new JLabel("Phone Number");
        phoneLabel.setForeground(DesignColour.TEXT_WHITE);
        phoneLabel.setBounds(100, y, 150, 20);
        formContainer.add(phoneLabel);
        
        phoneField = new JTextField();
        phoneField.setBounds(100, y + 25, 400, 35);
        DesignColour.styleField(phoneField);
        formContainer.add(phoneField);
        
        y += rowHeight + 10;

        // Gender
        JLabel genderLabel = new JLabel("Gender");
        genderLabel.setForeground(DesignColour.TEXT_WHITE);
        genderLabel.setBounds(100, y, 150, 20);
        formContainer.add(genderLabel);
        
        String[] genders = {"Male", "Female", "Prefer not to say"};
        genderCombo = new JComboBox<>(genders);
        genderCombo.setBounds(100, y + 25, 400, 35);
        genderCombo.setBackground(DesignColour.HEADER_GRAY);
        formContainer.add(genderCombo);
        
        y += rowHeight + 20;

        // Role-specific section
        roleSpecificLabel = new JLabel();
        roleSpecificLabel.setForeground(DesignColour.TEXT_WHITE);
        roleSpecificLabel.setFont(new Font("Arial", Font.BOLD, 14));
        roleSpecificLabel.setBounds(100, y, 400, 20);
        formContainer.add(roleSpecificLabel);
        
        y += 30;

        // Company field (for organizers)
        companyLabel = new JLabel("Company:");
        companyLabel.setForeground(DesignColour.TEXT_WHITE);
        companyLabel.setBounds(100, y, 150, 20);
        companyLabel.setVisible(false);
        formContainer.add(companyLabel);
        
        companyField = new JTextField();
        companyField.setBounds(100, y + 25, 400, 35);
        DesignColour.styleField(companyField);
        companyField.setVisible(false);
        formContainer.add(companyField);
        
        // Bio area (for speakers)
        bioLabel = new JLabel("Bio:");
        bioLabel.setForeground(DesignColour.TEXT_WHITE);
        bioLabel.setBounds(100, y, 150, 20);
        bioLabel.setVisible(false);
        formContainer.add(bioLabel);
        
        bioArea = new JTextArea(5, 30);
        bioArea.setBounds(100, y + 25, 400, 100);
        bioArea.setBackground(DesignColour.HEADER_GRAY);
        bioArea.setForeground(DesignColour.TEXT_BLACK);
        bioArea.setLineWrap(true);
        bioArea.setWrapStyleWord(true);
        bioArea.setVisible(false);
        formContainer.add(bioArea);

        y += 120;
        
        int buttonY = 680;

        if(currentUser instanceof Speaker) {
            buttonY = 700;
        }

        // Buttons
        updateBtn = new RoundedButton("Update");
        updateBtn.setBounds(100, buttonY, 120, 40);
        updateBtn.addActionListener(e -> updateProfile());
        formContainer.add(updateBtn);
        
        cancelBtn = new RoundedButton("Cancel");
        cancelBtn.setBounds(240, buttonY, 120, 40);
        cancelBtn.addActionListener(e -> mainFrame.showEventsPanel());
        formContainer.add(cancelBtn);

        // Adjust container height based on role
        if (currentUser instanceof Organizer) {
            formContainer.setPreferredSize(new Dimension(600, 850));
        } else if (currentUser instanceof Speaker) {
            formContainer.setPreferredSize(new Dimension(600, 900));
        } else {
            formContainer.setPreferredSize(new Dimension(600, 800));
        }

        // Center the whole container
        mainPanel.add(formContainer, new GridBagConstraints());
        // Wrap in JScrollPane
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(null);

        scrollPane.getViewport().setScrollMode(JViewport.BLIT_SCROLL_MODE);
        
        // Add scroll pane to the panel
        setLayout(new BorderLayout());
        add(scrollPane, BorderLayout.CENTER);
    }

    private void resetRoleSpecificFields() {
        if (companyLabel != null) companyLabel.setVisible(false);
        if (companyField != null) companyField.setVisible(false);
        if (bioLabel != null) bioLabel.setVisible(false);
        if (bioArea != null) bioArea.setVisible(false);
    }

    private void showOrganizerFields() {
        Organizer org = (Organizer) currentUser;
        
        System.out.println("Organizer ID: " + org.getOrganizerId());
        System.out.println("Company: " + (org.getCompany() != null ? org.getCompany() : "Not set"));
        
        // Show company field
        roleSpecificLabel.setText("Organization Information");
        // Make company field and its label visible
        companyField.setVisible(true);
        companyLabel.setVisible(true);
        companyField.setText(org.getCompany() != null ? org.getCompany() : "");
    }
    
    private void showSpeakerFields() {
        resetRoleSpecificFields();
        Speaker speaker = (Speaker) currentUser;
        
        System.out.println("Speaker ID: " + speaker.getSpeakerId());
        System.out.println("Bio: " + (speaker.getBio() != null ? speaker.getBio() : "Not set"));
        
        // Show bio field
        roleSpecificLabel.setText("Professional Information");
        // Make bio area and its label visible
        bioLabel.setVisible(true);
        bioArea.setVisible(true);
        bioArea.setText(speaker.getBio() != null ? speaker.getBio() : "");
    }
    
    private void showAttendeeFields() {
        resetRoleSpecificFields();
        Attendee attendee = (Attendee) currentUser;
        
        System.out.println("Attendee ID: " + attendee.getAttendeeId());
        System.out.println("Tickets: " + attendee.getTicketCount());
        roleSpecificLabel.setText("Attendee Information");
    }
    
    private void updateProfile() {
        String newUsername = usernameField.getText().trim();
        String newEmail = emailField.getText().trim();
        String newPhone = phoneField.getText().trim();
        String gender = (String) genderCombo.getSelectedItem();
        
        if (newUsername.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Check if username is taken (and it's not the current user)
        if (!newUsername.equals(currentUser.getUsername()) && userManager.isUsernameTaken(newUsername)) {
            JOptionPane.showMessageDialog(this, "Username already taken!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (newEmail.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Email cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (newPhone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Phone number cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Update user fields
        currentUser.setUsername(newUsername);
        currentUser.setEmail(newEmail);
        currentUser.setPhone(newPhone);
        currentUser.setGender(gender);  // Save gender
        
        // Update role-specific data
        if (currentUser instanceof Organizer) {
            String company = companyField.getText().trim();
            ((Organizer) currentUser).setCompany(company);
            System.out.println("Updated company: " + company);
        } else if (currentUser instanceof Speaker) {
            String bio = bioArea.getText().trim();
            ((Speaker) currentUser).setBio(bio);
            System.out.println("Updated bio: " + bio);
        }
        
        // Save all users to file
        userManager.saveUsersToFile();
        
        // Update the current user object in MainFrame
        mainFrame.setCurrentUser(currentUser);
        
        JOptionPane.showMessageDialog(this, 
            "Profile updated successfully!\n\n" +
            "Username: " + newUsername + "\n" +
            "Email: " + newEmail + "\n" +
            "Phone: " + newPhone + "\n" +
            "Gender: " + gender,
            "Success", JOptionPane.INFORMATION_MESSAGE);
        
        // Refresh the sidebar to show updated name
        if (currentUser instanceof Organizer) {
            mainFrame.showOrganizerPanel();
        } else if (currentUser instanceof Attendee) {
            mainFrame.showAttendeePanel();
        } else if (currentUser instanceof Speaker) {
            mainFrame.showSpeakerPanel();
        }
    }
}