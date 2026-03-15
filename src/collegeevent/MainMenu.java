package collegeevent;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MainMenu extends JFrame {
    public MainMenu() {
        setTitle("College Event Management System");
        setSize(500, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(6, 2, 10, 10));

        JButton btnEventCreation = new JButton("Create Event");
        JButton btnStudentReg = new JButton("Student Registration");
        JButton btnEventList = new JButton("View Events");
        JButton btnEventReg = new JButton("Register for Event");
        JButton btnOrganizer = new JButton("Organizer Management");
        JButton btnFeedback = new JButton("Feedback");
        JButton btnVenue = new JButton("Venue Management");
        JButton btnNotification = new JButton("Notification System");
        JButton btnReport = new JButton("Generate Reports");
        JButton btnExit = new JButton("Exit");

        add(btnEventCreation);
        add(btnStudentReg);
        add(btnEventList);
        add(btnEventReg);
        add(btnOrganizer);
        add(btnFeedback);
        add(btnVenue);
        add(btnNotification);
        add(btnReport);
        add(btnExit);

        // Action Listeners to open other windows
        btnEventCreation.addActionListener(e -> new EventCreation().setVisible(true));
        btnStudentReg.addActionListener(e -> new StudentRegistration().setVisible(true));
        btnEventList.addActionListener(e -> new EventList().setVisible(true));
        btnEventReg.addActionListener(e -> new EventRegistration().setVisible(true));
        btnOrganizer.addActionListener(e -> new OrganizerManagement().setVisible(true));
        btnFeedback.addActionListener(e -> new Feedback().setVisible(true));
        btnVenue.addActionListener(e -> new VenueManagement().setVisible(true));
        btnNotification.addActionListener(e -> new NotificationSystem().setVisible(true));
        btnReport.addActionListener(e -> new ReportGeneration().setVisible(true));
        btnExit.addActionListener(e -> System.exit(0));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainMenu().setVisible(true);
        });
    }
}
