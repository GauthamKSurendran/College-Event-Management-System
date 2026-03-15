package collegeevent;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class EventList extends JFrame {
    private DefaultTableModel model;
    private JTable table;

    public EventList() {
        setTitle("Events");
        setSize(760, 420);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8,8));
        JPanel top = new JPanel();
        JButton btnRefresh = new JButton("Refresh");
        JButton btnDelete = new JButton("Delete Selected");
        top.add(btnRefresh); top.add(btnDelete);

        model = new DefaultTableModel(new Object[]{"ID","Name","Date","Venue","Description"}, 0) {
            public boolean isCellEditable(int r,int c){ return false; }
        };
        table = new JTable(model);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnRefresh.addActionListener(e -> loadEvents());
        btnDelete.addActionListener(e -> deleteSelected());

        loadEvents();
    }

    private void loadEvents() {
        model.setRowCount(0);
        String sql = "SELECT event_id, event_name, event_date, venue, description FROM events";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("event_id"),
                        rs.getString("event_name"),
                        rs.getDate("event_date"),
                        rs.getString("venue"),
                        rs.getString("description")
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading events: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void deleteSelected() {
        int r = table.getSelectedRow();
        if (r == -1) { JOptionPane.showMessageDialog(this, "Select an event to delete."); return; }
        int id = (int) model.getValueAt(r, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete event ID " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        String sql = "DELETE FROM events WHERE event_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Event deleted.");
            loadEvents();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error deleting event: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}
