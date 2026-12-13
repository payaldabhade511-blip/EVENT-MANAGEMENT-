package ems;

import javax.swing.*;
import java.sql.*;

public class ForgotPasswordFrame extends JFrame {

    JTextField txtEmail;
    JPasswordField txtNew;

    public ForgotPasswordFrame() {
        setTitle("Reset Password");
        setSize(380, 280); // Increased size for better button layout
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        BackgroundPanel bg = new BackgroundPanel();
        setContentPane(bg);
        bg.setLayout(null);

        JLabel l1 = new JLabel("Registered Email");
        l1.setBounds(40, 50, 120, 25);
        bg.add(l1);

        txtEmail = new JTextField();
        txtEmail.setBounds(170, 50, 150, 25);
        bg.add(txtEmail);

        JLabel l2 = new JLabel("New Password");
        l2.setBounds(40, 90, 120, 25);
        bg.add(l2);

        txtNew = new JPasswordField();
        txtNew.setBounds(170, 90, 150, 25);
        bg.add(txtNew);

        JButton btnReset = new JButton("Reset Password");
        btnReset.setBounds(40, 150, 140, 30);
        bg.add(btnReset);

        JButton btnBack = new JButton("Back to Login");
        btnBack.setBounds(190, 150, 130, 30);
        bg.add(btnBack);

        btnReset.addActionListener(e -> reset());
        
        btnBack.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
    }

    void reset() {
        String email = txtEmail.getText().trim();
        String newPass = new String(txtNew.getPassword());

        // 1. Validation: check for empty fields
        if (email.isEmpty() || newPass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both Email and New Password.");
            return;
        }

        // 2. Database Update Logic
        String sql = "UPDATE admin SET password = ? WHERE email = ?";
        
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, newPass);
            ps.setString(2, email);

            int result = ps.executeUpdate();
            
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Password successfully updated!");
                new LoginFrame().setVisible(true);
                dispose();
            } else {
                // This triggers if the email doesn't exist in the admin table
                JOptionPane.showMessageDialog(this, "Email address not found in our records.", 
                                              "Reset Failed", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}