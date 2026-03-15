package collegeevent;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class ReportGeneration extends JFrame {
    private JTextArea txtReport;

    public ReportGeneration() {
        setTitle("Reports");
        setSize(720, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8,8));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnRefresh = new JButton("Refresh");
        top.add(btnRefresh);
        txtReport = new JTextArea();
        txtReport.setEditable(false);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(txtReport), BorderLayout.CENTER);

        btnRefresh.addActionListener(e -> loadReports());
        loadReports();
    }

    private void loadReports() {
        StringBuilder sb = new StringBuilder();
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement()) {

            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM events");
            if (rs.next()) sb.append("Total events: ").append(rs.getInt(1)).append("\n");

            rs = st.executeQuery("SELECT COUNT(*) FROM students");
            if (rs.next()) sb.append("Total students: ").append(rs.getInt(1)).append("\n\n");

            sb.append("Participants per event:\n");
            rs = st.executeQuery(
                "SELECT e.event_name, COUNT(r.reg_id) AS participants " +
                "FROM events e LEFT JOIN registrations r ON e.event_id = r.event_id " +
                "GROUP BY e.event_id, e.event_name"
            );
            while (rs.next()) sb.append(" - ").append(rs.getString("event_name")).append(": ").append(rs.getInt("participants")).append("\n");

            txtReport.setText(sb.toString());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error generating report: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}
