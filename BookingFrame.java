package ems;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;

public class BookingFrame extends JFrame {

    private JTextField txtId, txtDate;
    private JComboBox<String> cbClient, cbEvent;
    private JTable table;
    private DefaultTableModel model;

    public BookingFrame() {
        setTitle("EMS | Booking & Reservation Management");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        BackgroundPanel bg = new BackgroundPanel();
        setContentPane(bg);
        bg.setLayout(null);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();

        // Header
        JLabel lblHeader = new JLabel("Reservation Portal", SwingConstants.CENTER);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblHeader.setForeground(Color.WHITE);
        lblHeader.setBounds(0, 40, screen.width, 50);
        bg.add(lblHeader);

        // Input Card
        JPanel inputCard = new JPanel();
        inputCard.setLayout(null);
        inputCard.setBackground(new Color(255, 255, 255, 220));
        inputCard.setBounds(50, 120, 360, 500);
        bg.add(inputCard);

        addStyledLabel(inputCard, "Booking Reference ID", 30);
        txtId = addStyledTextField(inputCard, 60);

        addStyledLabel(inputCard, "Select Client ID", 120);
        cbClient = new JComboBox<>();
        cbClient.setBounds(30, 150, 300, 35);
        cbClient.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        inputCard.add(cbClient);

        addStyledLabel(inputCard, "Select Event ID", 210);
        cbEvent = new JComboBox<>();
        cbEvent.setBounds(30, 240, 300, 35);
        cbEvent.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        inputCard.add(cbEvent);

        addStyledLabel(inputCard, "Event Date (yyyy-mm-dd)", 300);
        txtDate = addStyledTextField(inputCard, 330);

        // Buttons
        JButton btnBook = new JButton("BOOK");
        btnBook.setBounds(30, 410, 140, 50);
        styleButton(btnBook, new Color(155, 89, 182));
        inputCard.add(btnBook);

        JButton btnDelete = new JButton("DELETE");
        btnDelete.setBounds(190, 410, 140, 50);
        styleButton(btnDelete, new Color(231, 76, 60));
        inputCard.add(btnDelete);

        // Table Setup
        model = new DefaultTableModel(new String[]{"Ref ID", "Client ID", "Event ID", "Date", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(230, 230, 230));
        table.setSelectionBackground(new Color(155, 89, 182, 100));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 15));
        header.setBackground(new Color(44, 62, 80));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(100, 40));

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setBounds(460, 120, screen.width - 560, screen.height - 300);
        bg.add(sp);

        // Load Data
        loadClients();
        loadEvents();
        loadBookings();

        // Listeners
        btnBook.addActionListener(e -> bookEvent());
        btnDelete.addActionListener(e -> deleteBooking());
    }

    private void addStyledLabel(JPanel p, String text, int y) {
        JLabel lbl = new JLabel(text.toUpperCase());
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(127, 140, 141));
        lbl.setBounds(35, y, 200, 20);
        p.add(lbl);
    }

    private JTextField addStyledTextField(JPanel p, int y) {
        JTextField tf = new JTextField();
        tf.setBounds(30, y, 300, 35);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(155, 89, 182)));
        tf.setOpaque(false);
        p.add(tf);
        return tf;
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder());
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    void loadClients() {
        try (Connection con = DbConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT client_id FROM clients")) {
            cbClient.removeAllItems();
            while (rs.next()) { cbClient.addItem(rs.getString("client_id")); }
        } catch (Exception e) { e.printStackTrace(); }
    }

    void loadEvents() {
        try (Connection con = DbConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT event_id FROM events")) {
            cbEvent.removeAllItems();
            while (rs.next()) { cbEvent.addItem(rs.getString("event_id")); }
        } catch (Exception e) { e.printStackTrace(); }
    }

    void loadBookings() {
        try (Connection con = DbConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM bookings")) {
            model.setRowCount(0);
            while (rs.next()) {
                model.addRow(new Object[]{ rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getDate(4), rs.getString(5) });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    void deleteBooking() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking from the table to delete!");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to cancel this booking?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection con = DbConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("DELETE FROM bookings WHERE booking_id = ?")) {
                int id = (int) model.getValueAt(row, 0);
                ps.setInt(1, id);
                ps.executeUpdate();
                
                JOptionPane.showMessageDialog(this, "Booking Deleted Successfully!");
                loadBookings();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }

    void bookEvent() {
        String idStr = txtId.getText().trim();
        String dateStr = txtDate.getText().trim();

        if (idStr.isEmpty() || dateStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Booking ID and Date!");
            return;
        }

        try (Connection con = DbConnection.getConnection()) {
            // 1. Insert Booking
            try (PreparedStatement ps = con.prepareStatement("INSERT INTO bookings VALUES(?,?,?,?,?)")) {
                ps.setInt(1, Integer.parseInt(idStr));
                ps.setInt(2, Integer.parseInt(cbClient.getSelectedItem().toString()));
                ps.setInt(3, Integer.parseInt(cbEvent.getSelectedItem().toString()));
                ps.setDate(4, java.sql.Date.valueOf(dateStr));
                ps.setString(5, "Booked");
                ps.executeUpdate();
            }

            // 2. Fetch details for Email
            String detailSql = "SELECT c.email, e.name, e.price, e.venue FROM clients c, events e WHERE c.client_id = ? AND e.event_id = ?";
            try (PreparedStatement psDetail = con.prepareStatement(detailSql)) {
                psDetail.setInt(1, Integer.parseInt(cbClient.getSelectedItem().toString()));
                psDetail.setInt(2, Integer.parseInt(cbEvent.getSelectedItem().toString()));
                try (ResultSet rs = psDetail.executeQuery()) {
                    if (rs.next()) {
                        String email = rs.getString("email");
                        String name = rs.getString("name");
                        String price = rs.getString("price");
                        String venue = rs.getString("venue");
                        
                        // Email in background thread
                        new Thread(() -> EmailSender.sendBookingSlip(email, idStr, name, price, dateStr, venue)).start();
                    }
                }
            }

            JOptionPane.showMessageDialog(this, "Booking Confirmed & Slip Sent to Email");
            loadBookings();
            txtId.setText("");
            txtDate.setText("");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Booking ID must be a number!");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Date Format! Use yyyy-mm-dd");
        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this, "Booking ID already exists!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage());
        }
    }
}