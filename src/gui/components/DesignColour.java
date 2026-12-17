package gui.components;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class DesignColour {
    public static final Color SIDEBAR_BLACK = Color.BLACK;
    public static final Color HEADER_GRAY = new Color(211, 211, 211);
    public static final Color HINT_COLOR = new Color(150, 150, 150);
    public static final Color ACTIVE_TEXT = Color.BLACK;

    // Background Colours
    public static final Color BG_DARK = new Color(30,30,30);
    public static final Color BG_LIGHT = new Color(45, 45, 45);
    
    // Text Colours
    public static final Color TEXT_WHITE = Color.WHITE;
    public static final Color TEXT_BLACK = Color.BLACK;
    public static final Color TEXT_GREY = new Color(189,195,199);

    // Button Colors
    public static final Color BUTTON_DARK = new Color(15,15,15);
    public static final Color BUTTON_PRIMARY = new Color(46, 204, 113);
    public static final Color BUTTON_DANGER = new Color(231, 76, 60);
    public static final Color BUTTON_WARNING = new Color(241, 196, 15);

    // Card Colours
    public static final Color MENU_BG = new Color(44, 62, 80);
    public static final Color MENU_ITEM = new Color(52, 73, 94);
    
    // Border Colors
    public static final Color BORDER_LIGHT = new Color(200,200,200); 

    public static void styleField(JTextField field) {
        field.setPreferredSize(new Dimension(300, 40));
        field.setBackground(Color.WHITE);
        field.setForeground(ACTIVE_TEXT);
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)), 
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
    }

    public static void addPlaceholder(JTextField field, String hint) {
        field.setText(hint);
        field.setForeground(HINT_COLOR);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(hint)) {
                    field.setText("");
                    field.setForeground(ACTIVE_TEXT);
                    if (field instanceof JPasswordField) ((JPasswordField) field).setEchoChar('•');
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setText(hint);
                    field.setForeground(HINT_COLOR);
                    if (field instanceof JPasswordField) ((JPasswordField) field).setEchoChar((char) 0);
                }
            }
        });
    }
}