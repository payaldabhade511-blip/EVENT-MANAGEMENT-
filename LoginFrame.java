package ems;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginFrame extends JFrame {

    JTextField txtUser;
    JPasswordField txtPass;

    public LoginFrame() {
        setTitle("EMS | Secure Login");
        
        // Full screen to match your professional BackgroundPanel
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        BackgroundPanel bg = new BackgroundPanel();
        setContentPane(bg);
        bg.setLayout(null);

        // --- UI Center Logic ---
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int panelWidth = 400;
        int panelHeight = 450;
        int x = (screen.width - panelWidth) / 2;
        int y = (screen.height - panelHeight) / 2;

        // --- Main Login Container (The "Card") ---
        JPanel loginCard = new JPanel();
        loginCard.setLayout(null);
        loginCard.setBackground(new Color(255, 255, 255, 220)); // Elegant transparency
        loginCard.setBounds(x, y, panelWidth, panelHeight);
        bg.add(loginCard);

        // Title within the card
        JLabel lblTitle = new JLabel("Welcome Back", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(new Color(44, 62, 80));
        lblTitle.setBounds(0, 30, panelWidth, 40);
        loginCard.add(lblTitle);

        JLabel lblSub = new JLabel("Please login to your account", SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSub.setForeground(Color.GRAY);
        lblSub.setBounds(0, 70, panelWidth, 20);
        loginCard.add(lblSub);

        // Labels and Inputs
        JLabel l1 = new JLabel("Username");
        l1.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l1.setBounds(50, 120, 100, 25);
        loginCard.add(l1);

        txtUser = new JTextField();
        txtUser.setBounds(50, 150, 300, 35);
        txtUser.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUser.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(52, 152, 219)));
        loginCard.add(txtUser);

        JLabel l2 = new JLabel("Password");
        l2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l2.setBounds(50, 200, 100, 25);
        loginCard.add(l2);

        txtPass = new JPasswordField();
        txtPass.setBounds(50, 230, 300, 35);
        txtPass.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPass.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(52, 152, 219)));
        loginCard.add(txtPass);

        // Buttons
        JButton btnLogin = new JButton("LOGIN");
        btnLogin.setBounds(50, 300, 300, 40);
        styleButton(btnLogin, new Color(52, 152, 219), Color.WHITE);
        loginCard.add(btnLogin);

        JButton btnReg = new JButton("Create New Account");
        btnReg.setBounds(50, 355, 300, 30);
        styleButton(btnReg, Color.WHITE, new Color(52, 152, 219));
        btnReg.setBorder(BorderFactory.createLineBorder(new Color(52, 152, 219)));
        loginCard.add(btnReg);

        JButton btnForgot = new JButton("Forgot Password?");
        btnForgot.setBounds(50, 395, 300, 25);
        btnForgot.setContentAreaFilled(false);
        btnForgot.setBorderPainted(false);
        btnForgot.setForeground(new Color(127, 140, 141));
        btnForgot.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginCard.add(btnForgot);

        // Action Listeners (Original Logic Retained)
        btnLogin.addActionListener(e -> login());
        
        btnReg.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            this.dispose();
        });

        btnForgot.addActionListener(e -> {
            new ForgotPasswordFrame().setVisible(true);
            this.dispose();
        });
    }

    // Helper to style buttons quickly
    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // --- ORIGINAL LOGIC RETAINED ---
    void login() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both Username and Password");
            return;
        }

        String sql = "SELECT * FROM admin WHERE username=? AND password=?";
        
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, user);
            ps.setString(2, pass);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "Login Successful! Welcome " + user);
                    new DashboardFrame().setVisible(true);
                    this.dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid Username or Password", "Login Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "An unexpected error occurred.");
        }
    }
}