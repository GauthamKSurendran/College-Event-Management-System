package collegeevent;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class EventCreation extends JFrame {
    private JTextField txtName, txtDate, txtVenue;
    private JTextArea txtDesc;

    public EventCreation() {
        setTitle("Create Event");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(5, 2, 10, 10));

        JLabel lblName = new JLabel("Event Name:");
        JLabel lblDate = new JLabel("Event Date (YYYY-MM-DD):");
        JLabel lblVenue = new JLabel("Venue:");
        JLabel lblDesc = new JLabel("Description:");

        txtName = new JTextField();
        txtDate = new JTextField();
        txtVenue = new JTextField();
        txtDesc = new JTextArea();

        JButton btnSave = new JButton("Save Event");

        add(lblName); add(txtName);
        add(lblDate); add(txtDate);
        add(lblVenue); add(txtVenue);
        add(lblDesc); add(txtDesc);
        add(new JLabel("")); add(btnSave);

        btnSave.addActionListener(e -> saveEvent());
    }

    private void saveEvent() {
        String name = txtName.getText();
        String date = txtDate.getText();
        String venue = txtVenue.getText();
        String desc = txtDesc.getText();

        try (Connection conn = DBConnection.getConnection()) {
            String query = "INSERT INTO events (event_name, event_date, venue, description) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, name);
            ps.setString(2, date);
            ps.setString(3, venue);
            ps.setString(4, desc);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Event Created Successfully!");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
