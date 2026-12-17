package gui.panels;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

import gui.components.RoundedButton;

public class AttendanceCodeDialog extends JDialog {
    
    private JTextField[] codeFields;
    private String enteredCode;
    private boolean confirmed;
    
    public AttendanceCodeDialog(JFrame parent, String eventName) {
        super(parent, "Event Check-In", true);
        setSize(600, 250);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(35, 35, 35));
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(35, 35, 35));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Title
        JLabel titleLabel = new JLabel("Enter Attendance Code for " + eventName);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Code input panel
        JPanel codePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 20));
        codePanel.setBackground(new Color(35, 35, 35));
        
        codeFields = new JTextField[6];
        for (int i = 0; i < 6; i++) {
            final int index = i;
            codeFields[i] = new JTextField();
            codeFields[i].setHorizontalAlignment(JTextField.CENTER);
            codeFields[i].setFont(new Font("Arial", Font.BOLD, 24));
            codeFields[i].setPreferredSize(new Dimension(50, 50));
            codeFields[i].setDocument(new javax.swing.text.PlainDocument() {
                @Override
                public void insertString(int offs, String str, javax.swing.text.AttributeSet a) 
                        throws javax.swing.text.BadLocationException {
                    if (getLength() + str.length() > 1) {
                        return;
                    }
                    super.insertString(offs, str, a);
                }
            });
            
            codeFields[i].addKeyListener(new KeyAdapter() {
                @Override
                public void keyReleased(KeyEvent e) {
                    if (codeFields[index].getText().length() == 1 && index < 5) {
                        codeFields[index + 1].requestFocus();
                    }
                }
            });
            
            codePanel.add(codeFields[i]);
        }
        
        mainPanel.add(codePanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(new Color(35, 35, 35));
        
        RoundedButton confirmBtn = new RoundedButton("Confirm");
        confirmBtn.setNormalBgColor(new Color(46, 204, 113));
        confirmBtn.setPreferredSize(new Dimension(120, 40));
        confirmBtn.addActionListener(e -> confirmCode());
        buttonPanel.add(confirmBtn);
        
        RoundedButton cancelBtn = new RoundedButton("Cancel");
        cancelBtn.setNormalBgColor(new Color(149, 165, 166));
        cancelBtn.setPreferredSize(new Dimension(100, 40));
        cancelBtn.addActionListener(e -> {
            confirmed = false;
            dispose();
        });
        buttonPanel.add(cancelBtn);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void confirmCode() {
        StringBuilder code = new StringBuilder();
        for (JTextField field : codeFields) {
            if (field.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter all 6 digits!", "Incomplete Code", JOptionPane.WARNING_MESSAGE);
                return;
            }
            code.append(field.getText());
        }
        enteredCode = code.toString();
        confirmed = true;
        dispose();
    }
    
    public String getEnteredCode() {
        return enteredCode;
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
}