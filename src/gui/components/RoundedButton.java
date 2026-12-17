package gui.components;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class RoundedButton extends JButton {

    private Color normalBgColor = Color.BLACK;
    private Color hoverBgColor = new Color(60, 60, 60);
    private Color selectedBgColor = new Color(211, 211, 211); // Light gray for selected
    private Color normalTextColor = Color.WHITE;
    private Color selectedTextColor = Color.BLACK;
    private boolean isSelected = false;
    private int cornerRadius = 25;

    public RoundedButton(String text) {
        super(text);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setForeground(Color.WHITE);
        setBackground(Color.BLACK);
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover Effect
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e){
                repaint();
            }
            @Override
            public void mouseExited(MouseEvent e){
                repaint();
            }
        });
    }

    // Custom Colors
    public void setNormalBgColor(Color color){ this.normalBgColor = color; }
    public void setSelectedBgColor(Color color){this.selectedBgColor = color;}
    public void setNormalTextColor(Color color){this.normalTextColor = color;}
    public void setSelectedTextColor(Color color){this.selectedTextColor = color;}
    public void setCornerRadius(int radius){this.cornerRadius = radius;}

    // Set selected state(for siedebar menu items)
    public void setSelected(boolean selected){
        this.isSelected = selected;
        repaint();
    }

    public boolean isSelected(){
        return isSelected;
    }

    // Toggle selected state
    public void toggleSelected(){
        this.isSelected = !this.isSelected;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // Determine colors based on state
        Color bgColor;
        Color textColor;
        
        if (isSelected) {
            bgColor = selectedBgColor;
            textColor = selectedTextColor;
        } else if (getModel().isRollover()) {
            bgColor = hoverBgColor;
            textColor = normalTextColor;
        } else {
            bgColor = normalBgColor;
            textColor = normalTextColor;
        }
        
        // Draw rounded background
        g2.setColor(bgColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
        
        // Draw text
        g2.setColor(textColor);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(getText())) / 2;
        int y = (getHeight() + fm.getAscent()) / 2 - 2;
        g2.drawString(getText(), x, y);
        
        g2.dispose();
    }
}