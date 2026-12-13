package ems;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;

public class ClientFrame extends JFrame {

    JTextField txtId, txtName, txtMobile, txtEmail;
    JTable table;
    DefaultTableModel model;

    public ClientFrame() {
        setTitle("EMS | Client Management");
        
        // 1. Full Screen Logic
        setExtendedState(JFrame.MAXIMIZED_BOTH); 
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Professional Background
        BackgroundPanel bg = new BackgroundPanel();
        setContentPane(bg);
        bg.setLayout(null);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();

        // --- Header Title ---
        JLabel lblHeader = new JLabel("Client Database", SwingConstants.CENTER);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblHeader.setForeground(Color.WHITE);
        lblHeader.setBounds(0, 40, screen.width, 50);
        bg.add(lblHeader);

        // --- Left Side: Styled Input Card ---
        JPanel inputCard = new JPanel();
        inputCard.setLayout(null);
        // Important: Set opaque to false for semi-transparent backgrounds
        inputCard.setOpaque(false); 
        inputCard.setBackground(new Color(255, 255, 255, 210)); 
        inputCard.setBounds(50, 120, 360, 550);
        bg.add(inputCard);

        // Custom painting for the card to ensure the semi-transparent color shows
        inputCard.setUI(new javax.swing.plaf.PanelUI() {
            @Override
            public void update(Graphics g, JComponent c) {
                g.setColor(c.getBackground());
                g.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 20, 20);
                super.paint(g, c);
            }
        });

        addStyledLabel(inputCard, "Client ID", 30);
        txtId = addStyledTextField(inputCard, 60);

        addStyledLabel(inputCard, "Full Name", 120);
        txtName = addStyledTextField(inputCard, 150);

        addStyledLabel(inputCard, "Mobile Number", 210);
        txtMobile = addStyledTextField(inputCard, 240);

        addStyledLabel(inputCard, "Email Address", 300);
        txtEmail = addStyledTextField(inputCard, 330);

        // Styled Buttons
        JButton btnAdd = new JButton("Add Client");
        btnAdd.setBounds(30, 420, 140, 45);
        styleButton(btnAdd, new Color(46, 204, 113)); // Success Green
        inputCard.add(btnAdd);

        JButton btnDelete = new JButton("Remove");
        btnDelete.setBounds(190, 420, 140, 45);
        styleButton(btnDelete, new Color(231, 76, 60)); // Danger Red
        inputCard.add(btnDelete);

        // --- Right Side: Professional Table View ---
        model = new DefaultTableModel(
                new String[]{"ID", "Client Name", "Phone / Mobile", "Email"}, 0);
        table = new JTable(model);
        
        // Table Visual Styling
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        table.setSelectionBackground(new Color(52, 152, 219, 150));
        table.setSelectionForeground(Color.WHITE);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(230, 230, 230));

        // Styled Table Header
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.setBackground(new Color(44, 62, 80));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(100, 40));

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        // Dynamic Table Scaling
        sp.setBounds(460, 120, screen.width - 560, screen.height - 300);
        bg.add(sp);

        loadClients();

        // Action Listeners
        btnAdd.addActionListener(e -> addClient());
        btnDelete.addActionListener(e -> deleteClient());
    }

    // --- GUI STYLING HELPERS ---
    private void addStyledLabel(JPanel p, String text, int y) {
        JLabel lbl = new JLabel(text.toUpperCase());
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(127, 140, 141));
        lbl.setBounds(35, y, 200, 20);
        p.add(lbl);
    }

    private JTextField addStyledTextField(JPanel p, int y) {
        JTextField tf = new JTextField();
        tf.setBounds(30, y, 300, 40);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        
        // FIX: setOpaque(false) prevents the "double writing" / ghosting effect
        tf.setOpaque(false); 
        
        // Professional Matte Underline
        tf.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(52, 152, 219)));
        tf.setBackground(new Color(255, 255, 255, 0)); // Transparent bg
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

    // --- LOGIC ---
    void loadClients() {
        try (Connection con = DbConnection.getConnection();
             ResultSet rs = con.createStatement().executeQuery("SELECT * FROM clients")) {
            model.setRowCount(0);
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("client_id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("email")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    void addClient() {
        if (txtId.getText().isEmpty() || txtName.getText().isEmpty() || txtEmail.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill ID, Name, and Email!");
            return;
        }
        try (Connection con = DbConnection.getConnection()) {
            String sql = "INSERT INTO clients (client_id, name, phone, email) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(txtId.getText().trim()));
            ps.setString(2, txtName.getText().trim());
            ps.setString(3, txtMobile.getText().trim());
            ps.setString(4, txtEmail.getText().trim());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Client Added Successfully!");
            loadClients();
            clearFields();
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "ID must be a number!");
        } catch (SQLIntegrityConstraintViolationException ice) {
            JOptionPane.showMessageDialog(this, "Client ID already exists!");
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void clearFields() {
        txtId.setText(""); txtName.setText(""); txtMobile.setText(""); txtEmail.setText("");
    }

    void deleteClient() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a client to delete!");
            return;
        }
        try (Connection con = DbConnection.getConnection()) {
            int id = (int) model.getValueAt(row, 0);
            PreparedStatement ps = con.prepareStatement("DELETE FROM clients WHERE client_id = ?");
            ps.setInt(1, id);
            ps.executeUpdate();
            loadClients();
        } catch (Exception e) { e.printStackTrace(); }
    }
}