package collegeevent;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class VenueManagement extends JFrame {
    private JTextField txtName, txtCapacity;
    private DefaultTableModel model;

    public VenueManagement() {
        setTitle("Venue Management");
        setSize(640, 420);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8,8));

        JPanel top = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints(); gbc.insets=new Insets(6,6,6,6); gbc.anchor=GridBagConstraints.WEST;

        gbc.gridx=0; gbc.gridy=0; top.add(new JLabel("Venue Name:"), gbc);
        txtName = new JTextField(16); gbc.gridx=1; top.add(txtName, gbc);

        gbc.gridx=0; gbc.gridy=1; top.add(new JLabel("Capacity:"), gbc);
        txtCapacity = new JTextField(8); gbc.gridx=1; top.add(txtCapacity, gbc);

        JButton btnAdd = new JButton("Add Venue"); gbc.gridx=0; gbc.gridy=2; gbc.gridwidth=2; top.add(btnAdd, gbc);

        model = new DefaultTableModel(new Object[]{"ID","Venue Name","Capacity"}, 0) { public boolean isCellEditable(int r,int c){ return false; } };
        JTable table = new JTable(model);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> addVenue());
        loadVenues();
    }

    private void addVenue() {
        String name = txtName.getText().trim();
        int cap = 0;
        try { cap = Integer.parseInt(txtCapacity.getText().trim()); } catch (Exception ignored) {}
        if (name.isEmpty()) { JOptionPane.showMessageDialog(this, "Name required."); return; }

        String sql = "INSERT INTO venues (venue_name, capacity) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setInt(2, cap);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Venue added.");
            txtName.setText(""); txtCapacity.setText("");
            loadVenues();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); ex.printStackTrace(); }
    }

    private void loadVenues() {
        model.setRowCount(0);
        String sql = "SELECT venue_id, venue_name, capacity FROM venues";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) model.addRow(new Object[]{ rs.getInt("venue_id"), rs.getString("venue_name"), rs.getInt("capacity") });
        } catch (Exception ex) { ex.printStackTrace(); }
    }
}
