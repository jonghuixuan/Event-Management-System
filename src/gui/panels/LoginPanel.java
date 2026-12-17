/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui.panels;

import java.awt.*;
import javax.swing.*;

import gui.components.DesignColour;
import gui.components.RoundedButton;
import service.UserManager;
import model.User;
import gui.MainFrame;


public class LoginPanel extends JPanel {
    
    private UserManager userManager;
    private MainFrame mainFrame;
    
    public LoginPanel(MainFrame mainFrame) {
        // Initialize UserManager (loads users from file)
        this.userManager = mainFrame.getUserManager();
        this.mainFrame = mainFrame;
        
        setLayout(new GridLayout(1, 2));

        // --- LEFT SIDE ---
        JPanel left = new JPanel(new GridBagLayout());
        left.setBackground(DesignColour.SIDEBAR_BLACK);
        JLabel welcome = new JLabel("WELCOME TO YAPP");
        welcome.setForeground(Color.WHITE);
        welcome.setFont(new Font("Arial", Font.BOLD, 28));
        left.add(welcome);

        // --- RIGHT SIDE ---
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(DesignColour.HEADER_GRAY);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = GridBagConstraints.RELATIVE; // Stacks components vertically
        gbc.insets = new Insets(10, 10, 10, 10);   // Margin between items
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 1. THE LOGIN WORD
        JLabel loginTitle = new JLabel("Login", SwingConstants.CENTER);
        loginTitle.setFont(new Font("Arial", Font.BOLD, 48)); // Large and Bold
        loginTitle.setForeground(Color.BLACK);
        // Giving it a specific height so it doesn't vanish
        loginTitle.setPreferredSize(new Dimension(300, 80)); 
        right.add(loginTitle, gbc);

        // 2. USERNAME FIELD
        JTextField usernameField = new JTextField();
        DesignColour.styleField(usernameField);
        DesignColour.addPlaceholder(usernameField, "Username");
        right.add(usernameField, gbc);
        
        // 3. PASSWORD FIELD
        JPasswordField passField = new JPasswordField();
        passField.setEchoChar('*');  // Hide password
        DesignColour.styleField(passField);
        DesignColour.addPlaceholder(passField, "Password");
        right.add(passField, gbc);

        // 4. SIGN IN BUTTON
        RoundedButton signInBtn = new RoundedButton("Sign in");
        signInBtn.setPreferredSize(new Dimension(150, 45));
        
        signInBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String pass = new String(passField.getPassword());
            if (username.isEmpty() || username.equals("Username")) {
                JOptionPane.showMessageDialog(this,
                        "Please enter username",
                        "Validation Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (pass.isEmpty() || pass.equals("Password")) {
                JOptionPane.showMessageDialog(this,
                        "Please enter password",
                        "Validation Error",
                        JOptionPane.WARNING_MESSAGE);
                return;      
            }
            
            User loggedInUser = userManager.login(username, pass);
            if(loggedInUser != null){
                mainFrame.setCurrentUser(loggedInUser);
                // Login successful - show appropriate dashboard
                JOptionPane.showMessageDialog(this,
                        "Welcome " + loggedInUser.getUsername() + " !",
                        "Login Successful",
                        JOptionPane.INFORMATION_MESSAGE);
                // Close Login window and open dashboard based on role
                switch(loggedInUser.getRole()){
                    case ORGANIZER:
                        mainFrame.showOrganizerPanel();
                        break;
                    case ATTENDEE:
                        mainFrame.showAttendeePanel();
                        break;
                    case SPEAKER:
                        mainFrame.showSpeakerPanel();
                        break;
                }
                // Switch method to open dashboard based on user role
            }else{
                // Login Falied
                JOptionPane.showMessageDialog(this,
                        "Invalid username or password!\nPlease try again.",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE);
                
                // Clear password field for entry
                passField.setText("");
                passField.requestFocus();
            }
        });

        // Wrapper to keep button on the right
        JPanel btnWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnWrapper.setOpaque(false);
        btnWrapper.add(signInBtn);
        right.add(btnWrapper, gbc);

        add(left); 
        add(right);
    }
    
}
