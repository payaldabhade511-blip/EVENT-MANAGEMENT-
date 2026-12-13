package ems;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class EventFrame extends JFrame {

    JTextField txtId, txtName, txtType, txtDate, txtVenue, txtPrice;
    JTable table;
    DefaultTableModel model;

    public EventFrame() {
        setTitle("Professional Event Management");
        
        // 1. Full Screen Logic
        setExtendedState(JFrame.MAXIMIZED_BOTH); 
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Professional Background
        BackgroundPanel bg = new BackgroundPanel();
        setContentPane(bg);
        bg.setLayout(null);

        // Get Screen Dimensions for dynamic positioning
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int centerX = screen.width / 2;

        // Header
        JLabel lblHeader = new JLabel("Event Records", SwingConstants.CENTER);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblHeader.setForeground(Color.WHITE);
        lblHeader.setBounds(0, 30, screen.width, 40);
        bg.add(lblHeader);

        // Sidebar Panel for Inputs (Modern Look)
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(null);
        inputPanel.setBackground(new Color(255, 255, 255, 200)); // Semi-transparent white
        inputPanel.setBounds(50, 100, 350, 500);
        bg.add(inputPanel);

        // Labels and TextFields
        addStyledLabel(inputPanel, "Event ID:", 20);
        txtId = addStyledTextField(inputPanel, 20);

        addStyledLabel(inputPanel, "Event Name:", 80);
        txtName = addStyledTextField(inputPanel, 80);

        addStyledLabel(inputPanel, "Event Type:", 140);
        txtType = addStyledTextField(inputPanel, 140);

        addStyledLabel(inputPanel, "Date (yyyy-mm-dd):", 200);
        txtDate = addStyledTextField(inputPanel, 200);

        addStyledLabel(inputPanel, "Venue:", 260);
        txtVenue = addStyledTextField(inputPanel, 260);

        addStyledLabel(inputPanel, "Price:", 320);
        txtPrice = addStyledTextField(inputPanel, 320);

        // Styled Buttons
        JButton btnAdd = new JButton("Add Event");
        btnAdd.setBounds(30, 400, 130, 40);
        styleButton(btnAdd, new Color(46, 204, 113)); // Green
        inputPanel.add(btnAdd);

        JButton btnDelete = new JButton("Delete Event");
        btnDelete.setBounds(180, 400, 130, 40);
        styleButton(btnDelete, new Color(231, 76, 60)); // Red
        inputPanel.add(btnDelete);

        // Table Styling
        model = new DefaultTableModel(
            new String[]{"ID", "Name", "Type", "Date", "Venue", "Price"}, 0);
        table = new JTable(model);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(450, 100, screen.width - 550, screen.height - 250);
        bg.add(sp);

        loadEvents();

        btnAdd.addActionListener(e -> addEvent());
        btnDelete.addActionListener(e -> deleteEvent());
    }

    // --- GUI STYLING HELPERS ---
    private void addStyledLabel(JPanel p, String text, int y) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setBounds(20, y, 200, 25);
        p.add(lbl);
    }

    private JTextField addStyledTextField(JPanel p, int y) {
        JTextField tf = new JTextField();
        tf.setBounds(20, y + 25, 300, 30);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        p.add(tf);
        return tf;
    }

    private void styleButton(JButton btn, Color color) {
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder());
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // --- ORIGINAL LOGIC RETAINED ---
    void loadEvents() {
        try {
            model.setRowCount(0);
            Connection con = DbConnection.getConnection();
            ResultSet rs = con.createStatement().executeQuery("select * from events");
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt(1), rs.getString(2), rs.getString(3),
                    rs.getDate(4), rs.getString(5), rs.getDouble(6) 
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    void addEvent() {
        try {
            Connection con = DbConnection.getConnection();
            PreparedStatement ps = con.prepareStatement("insert into events values(?,?,?,?,?,?)");
            ps.setInt(1, Integer.parseInt(txtId.getText()));
            ps.setString(2, txtName.getText());
            ps.setString(3, txtType.getText());
            ps.setString(4, txtDate.getText());
            ps.setString(5, txtVenue.getText());
            ps.setDouble(6, Double.parseDouble(txtPrice.getText()));
            ps.executeUpdate();
            loadEvents();
            clearFields();
        } catch (Exception e) { 
            JOptionPane.showMessageDialog(this, "Error: Check inputs and Date format!");
        }
    }

    private void clearFields() {
        txtId.setText(""); txtName.setText(""); txtType.setText("");
        txtDate.setText(""); txtVenue.setText(""); txtPrice.setText("");
    }

    void deleteEvent() {
        try {
            int row = table.getSelectedRow();
            if(row != -1) {
                int id = (int) model.getValueAt(row, 0);
                Connection con = DbConnection.getConnection();
                con.createStatement().executeUpdate("delete from events where event_id=" + id);
                loadEvents();
            } else {
                JOptionPane.showMessageDialog(this, "Please select a row to delete.");
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}