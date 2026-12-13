package ems;

import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {

    public DashboardFrame() {
        setTitle("EMS | Administrator Dashboard");
        
        // Full screen setup
        setExtendedState(JFrame.MAXIMIZED_BOTH); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Use the professional BackgroundPanel
        BackgroundPanel bg = new BackgroundPanel();
        setContentPane(bg);
        bg.setLayout(null);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();

        // 1. Modern Header with Subtitle
        JLabel lblHeader = new JLabel("EVENT MANAGEMENT SYSTEM", SwingConstants.CENTER);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 42));
        lblHeader.setForeground(Color.WHITE);
        lblHeader.setBounds(0, 80, screen.width, 50);
        bg.add(lblHeader);

        JLabel lblSubHeader = new JLabel("Welcome to the Admin Control Panel", SwingConstants.CENTER);
        lblSubHeader.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        lblSubHeader.setForeground(new Color(200, 200, 200));
        lblSubHeader.setBounds(0, 130, screen.width, 30);
        bg.add(lblSubHeader);

        // 2. Navigation Container (Glassmorphism effect)
        int panelWidth = 800;
        int panelHeight = 400;
        JPanel navPanel = new JPanel();
        navPanel.setLayout(new GridLayout(2, 2, 30, 30)); // 2x2 Grid with spacing
        navPanel.setBackground(new Color(255, 255, 255, 30)); // Subtle transparent white
        navPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        navPanel.setBounds((screen.width - panelWidth) / 2, 220, panelWidth, panelHeight);
        bg.add(navPanel);

        // 3. Create Navigation Tiles
        JButton btnClient = createMenuTile("Clients", "Manage Customers", new Color(52, 152, 219));
        JButton btnEvent = createMenuTile("Events", "Schedule & Venues", new Color(46, 204, 113));
        JButton btnBooking = createMenuTile("Bookings", "Reservations & Status", new Color(155, 89, 182));
        JButton btnLogout = createMenuTile("Logout", "Exit Securely", new Color(231, 76, 60));

        navPanel.add(btnClient);
        navPanel.add(btnEvent);
        navPanel.add(btnBooking);
        navPanel.add(btnLogout);

        // 4. Action Listeners
        btnClient.addActionListener(e -> new ClientFrame().setVisible(true));
        btnEvent.addActionListener(e -> new EventFrame().setVisible(true));
        btnBooking.addActionListener(e -> new BookingFrame().setVisible(true));
        
        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", 
                          "Logout Confirmation", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new LoginFrame().setVisible(true);
            }
        });
    }

    // Helper Method to create a tile-style button
    private JButton createMenuTile(String title, String subtitle, Color accentColor) {
        // We use HTML for the text to allow for two lines (Title and Subtitle)
        String label = "<html><center><font size='6'><b>" + title + "</b></font><br>"
                     + "<font size='3'>" + subtitle + "</font></center></html>";
        
        JButton btn = new JButton(label);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        btn.setFocusPainted(false);
        btn.setBackground(new Color(255, 255, 255, 230)); // Semi-solid white
        btn.setForeground(new Color(44, 62, 80));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Professional Border with Accent Color
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 5, 0, accentColor), // Color strip at bottom
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // Hover Effect Logic (Optional but professional)
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(Color.WHITE);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(255, 255, 255, 230));
            }
        });
        
        return btn;
    }
}