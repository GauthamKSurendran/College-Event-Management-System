package collegeevent;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class EventRegistration extends JFrame {
    private JComboBox<Item> cbStudents, cbEvents;
    private DefaultTableModel model;

    public EventRegistration() {
        setTitle("Register Student for Event");
        setSize(760, 480);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8,8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        cbStudents = new JComboBox<>();
        cbEvents = new JComboBox<>();
        JButton btnRegister = new JButton("Register");

        top.add(new JLabel("Student:")); top.add(cbStudents);
        top.add(new JLabel("Event:")); top.add(cbEvents);
        top.add(btnRegister);

        model = new DefaultTableModel(new Object[]{"Reg ID","Student","Event"}, 0) {
            public boolean isCellEditable(int r,int c){ return false; }
        };
        JTable table = new JTable(model);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnRegister.addActionListener(e -> register());
        cbEvents.addActionListener(e -> loadRegistrations());

        loadStudents();
        loadEvents();
        loadRegistrations();
    }

    private void loadStudents() {
        cbStudents.removeAllItems();
        String sql = "SELECT student_id, name FROM students";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) cbStudents.addItem(new Item(rs.getInt("student_id"), rs.getString("name")));
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void loadEvents() {
        cbEvents.removeAllItems();
        String sql = "SELECT event_id, event_name FROM events";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) cbEvents.addItem(new Item(rs.getInt("event_id"), rs.getString("event_name")));
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void register() {
        Item s = (Item) cbStudents.getSelectedItem();
        Item e = (Item) cbEvents.getSelectedItem();
        if (s == null || e == null) { JOptionPane.showMessageDialog(this, "Select student and event."); return; }
        String sql = "INSERT INTO registrations (student_id, event_id) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, s.id);
            ps.setInt(2, e.id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Registered successfully.");
            loadRegistrations();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error registering (maybe already registered): " + ex.getMessage());
            ex.printStackTrace();
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void loadRegistrations() {
        model.setRowCount(0);
        Item eItem = (Item) cbEvents.getSelectedItem();
        String sql = "SELECT r.reg_id, s.name AS student, e.event_name AS event FROM registrations r JOIN students s ON r.student_id=s.student_id JOIN events e ON r.event_id=e.event_id";
        if (eItem != null) sql += " WHERE e.event_id = " + eItem.id;
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) model.addRow(new Object[]{ rs.getInt("reg_id"), rs.getString("student"), rs.getString("event")});
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private static class Item {
        int id; String name;
        Item(int id, String name) { this.id = id; this.name = name; }
        public String toString() { return name + " (ID:" + id + ")"; }
    }
}
