package ems;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class RegisterFrame extends JFrame {

    JTextField txtUser, txtEmail;
    JPasswordField txtPass;

    public RegisterFrame() {
        setTitle("EMS | Admin Registration");
        
        // Full screen to maintain consistency with the Login screen
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        BackgroundPanel bg = new BackgroundPanel();
        setContentPane(bg);
        bg.setLayout(null);

        // --- UI Center Logic ---
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int panelWidth = 400;
        int panelHeight = 500; // Slightly taller to fit three inputs
        int x = (screen.width - panelWidth) / 2;
        int y = (screen.height - panelHeight) / 2;

        // --- Main Registration Container (The "Card") ---
        JPanel regCard = new JPanel();
        regCard.setLayout(null);
        regCard.setBackground(new Color(255, 255, 255, 220)); // Elegant transparency
        regCard.setBounds(x, y, panelWidth, panelHeight);
        bg.add(regCard);

        // Title within the card
        JLabel lblTitle = new JLabel("Create Account", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(new Color(44, 62, 80));
        lblTitle.setBounds(0, 30, panelWidth, 40);
        regCard.add(lblTitle);

        JLabel lblSub = new JLabel("Register a new administrator", SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSub.setForeground(Color.GRAY);
        lblSub.setBounds(0, 70, panelWidth, 20);
        regCard.add(lblSub);

        // --- Input Fields ---
        // Username
        JLabel l1 = new JLabel("Username");
        l1.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l1.setBounds(50, 110, 100, 25);
        regCard.add(l1);

        txtUser = new JTextField();
        txtUser.setBounds(50, 140, 300, 35);
        txtUser.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUser.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(46, 204, 113))); // Green accent
        regCard.add(txtUser);

        // Email
        JLabel l2 = new JLabel("Email Address");
        l2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l2.setBounds(50, 190, 100, 25);
        regCard.add(l2);

        txtEmail = new JTextField();
        txtEmail.setBounds(50, 220, 300, 35);
        txtEmail.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtEmail.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(46, 204, 113)));
        regCard.add(txtEmail);

        // Password
        JLabel l3 = new JLabel("Password");
        l3.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l3.setBounds(50, 270, 100, 25);
        regCard.add(l3);

        txtPass = new JPasswordField();
        txtPass.setBounds(50, 300, 300, 35);
        txtPass.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPass.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(46, 204, 113)));
        regCard.add(txtPass);

        // --- Buttons ---
        JButton btnReg = new JButton("REGISTER NOW");
        btnReg.setBounds(50, 370, 300, 45);
        styleButton(btnReg, new Color(46, 204, 113), Color.WHITE); // Green professional theme
        regCard.add(btnReg);

        JButton btnBack = new JButton("Already have an account? Login");
        btnBack.setBounds(50, 430, 300, 25);
        btnBack.setContentAreaFilled(false);
        btnBack.setBorderPainted(false);
        btnBack.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnBack.setForeground(new Color(52, 152, 219));
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        regCard.add(btnBack);

        // Action Listeners
        btnReg.addActionListener(e -> register());
        
        btnBack.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });
    }

    // Button Styling Helper
    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder());
    }

    // --- LOGIC REMAINS UNCHANGED ---
    void register() {
        String user = txtUser.getText().trim();
        String email = txtEmail.getText().trim();
        String pass = new String(txtPass.getPassword());

        if (user.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address!");
            return;
        }

        String sql = "INSERT INTO admin(username, email, password) VALUES(?, ?, ?)";
        
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, user);
            ps.setString(2, email);
            ps.setString(3, pass);
            
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Registered Successfully!");
            
            new LoginFrame().setVisible(true);
            dispose();

        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(this, "Username already taken! Try another.", "Conflict", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}