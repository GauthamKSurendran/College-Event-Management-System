package collegeevent;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class NotificationSystem extends JFrame {
    private JTextField txtMessage;
    private DefaultTableModel model;

    public NotificationSystem() {
        setTitle("Notifications");
        setSize(720, 420);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8,8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        txtMessage = new JTextField(40);
        JButton btnSend = new JButton("Send Notification");
        top.add(new JLabel("Message:")); top.add(txtMessage); top.add(btnSend);

        model = new DefaultTableModel(new Object[]{"ID","Date Sent","Message"}, 0) { public boolean isCellEditable(int r,int c){ return false; } };
        JTable table = new JTable(model);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnSend.addActionListener(e -> sendNotification());
        loadNotifications();
    }

    private void sendNotification() {
        String msg = txtMessage.getText().trim();
        if (msg.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter a message."); return; }
        String sql = "INSERT INTO notifications (message) VALUES (?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, msg);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Notification saved.");
            txtMessage.setText("");
            loadNotifications();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); ex.printStackTrace(); }
    }

    private void loadNotifications() {
        model.setRowCount(0);
        String sql = "SELECT notif_id, date_sent, message FROM notifications ORDER BY date_sent DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) model.addRow(new Object[]{ rs.getInt("notif_id"), rs.getTimestamp("date_sent"), rs.getString("message") });
        } catch (Exception ex) { ex.printStackTrace(); }
    }
}
