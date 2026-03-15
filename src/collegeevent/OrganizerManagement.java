package collegeevent;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class OrganizerManagement extends JFrame {
    private JTextField txtName, txtContact;
    private DefaultTableModel model;

    public OrganizerManagement() {
        setTitle("Organizer Management");
        setSize(620, 420);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8,8));
        JPanel top = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints(); gbc.insets = new Insets(6,6,6,6); gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx=0; gbc.gridy=0; top.add(new JLabel("Name:"), gbc);
        txtName = new JTextField(16); gbc.gridx=1; top.add(txtName, gbc);

        gbc.gridx=0; gbc.gridy=1; top.add(new JLabel("Contact:"), gbc);
        txtContact = new JTextField(12); gbc.gridx=1; top.add(txtContact, gbc);

        JButton btnAdd = new JButton("Add Organizer"); gbc.gridx=0; gbc.gridy=2; gbc.gridwidth=2; top.add(btnAdd, gbc);

        model = new DefaultTableModel(new Object[]{"ID","Name","Contact"}, 0) { public boolean isCellEditable(int r,int c){ return false; } };
        JTable table = new JTable(model);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> addOrganizer());
        loadOrganizers();
    }

    private void addOrganizer() {
        String name = txtName.getText().trim();
        String contact = txtContact.getText().trim();
        if (name.isEmpty()) { JOptionPane.showMessageDialog(this, "Name required."); return; }
        String sql = "INSERT INTO organizers (name, contact) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, contact.isEmpty()?null:contact);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Organizer added.");
            txtName.setText(""); txtContact.setText("");
            loadOrganizers();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); ex.printStackTrace(); }
    }

    private void loadOrganizers() {
        model.setRowCount(0);
        String sql = "SELECT org_id, name, contact FROM organizers";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) model.addRow(new Object[]{ rs.getInt("org_id"), rs.getString("name"), rs.getString("contact")});
        } catch (Exception ex) { ex.printStackTrace(); }
    }
}
