package collegeevent;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class Feedback extends JFrame {
    private JComboBox<Item> cbStudents, cbEvents;
    private JTextArea txtFeedback;
    private DefaultTableModel model;

    public Feedback() {
        setTitle("Feedback");
        setSize(760, 480);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8,8));

        JPanel top = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints(); gbc.insets = new Insets(6,6,6,6); gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx=0; gbc.gridy=0; top.add(new JLabel("Student:"), gbc);
        cbStudents = new JComboBox<>(); gbc.gridx=1; top.add(cbStudents, gbc);

        gbc.gridx=0; gbc.gridy=1; top.add(new JLabel("Event:"), gbc);
        cbEvents = new JComboBox<>(); gbc.gridx=1; top.add(cbEvents, gbc);

        gbc.gridx=0; gbc.gridy=2; top.add(new JLabel("Feedback:"), gbc);
        txtFeedback = new JTextArea(4,30); gbc.gridx=1; top.add(new JScrollPane(txtFeedback), gbc);

        JButton btnSubmit = new JButton("Submit Feedback"); gbc.gridx=0; gbc.gridy=3; gbc.gridwidth=2; top.add(btnSubmit, gbc);

        model = new DefaultTableModel(new Object[]{"ID","Student","Event","Feedback"}, 0) { public boolean isCellEditable(int r,int c){ return false; } };
        JTable table = new JTable(model);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnSubmit.addActionListener(e -> submitFeedback());

        loadStudents(); loadEvents(); loadFeedbacks();
    }

    private void loadStudents() {
        cbStudents.removeAllItems();
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT student_id, name FROM students")) {
            while (rs.next()) cbStudents.addItem(new Item(rs.getInt("student_id"), rs.getString("name")));
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void loadEvents() {
        cbEvents.removeAllItems();
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT event_id, event_name FROM events")) {
            while (rs.next()) cbEvents.addItem(new Item(rs.getInt("event_id"), rs.getString("event_name")));
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void submitFeedback() {
        Item s = (Item) cbStudents.getSelectedItem();
        Item e = (Item) cbEvents.getSelectedItem();
        String fb = txtFeedback.getText().trim();
        if (s == null || e == null || fb.isEmpty()) { JOptionPane.showMessageDialog(this, "Select student, event and enter feedback."); return; }

        String sql = "INSERT INTO feedback (student_id, event_id, feedback_text) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, s.id);
            ps.setInt(2, e.id);
            ps.setString(3, fb);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Feedback submitted.");
            txtFeedback.setText("");
            loadFeedbacks();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); ex.printStackTrace(); }
    }

    private void loadFeedbacks() {
        model.setRowCount(0);
        String sql = "SELECT feedback_id, student_id, event_id, feedback_text FROM feedback";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                int sid = rs.getInt("student_id");
                int eid = rs.getInt("event_id");
                String studentName = lookupName("students", "student_id", sid, "name");
                String eventName = lookupName("events", "event_id", eid, "event_name");
                model.addRow(new Object[]{ rs.getInt("feedback_id"), studentName, eventName, rs.getString("feedback_text") });
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private String lookupName(String table, String idCol, int id, String nameCol) {
        String sql = "SELECT " + nameCol + " FROM " + table + " WHERE " + idCol + " = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString(1);
        } catch (Exception ex) { ex.printStackTrace(); }
        return "N/A";
    }

    private static class Item { int id; String name; Item(int id, String name){this.id=id;this.name=name;} public String toString(){return name + " (ID:" + id + ")";} }
}
