package collegeevent;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StudentRegistration extends JFrame {
    private JTextField txtName, txtEmail, txtDept;
    private DefaultTableModel model;

    public StudentRegistration() {
        setTitle("Student Registration");
        setSize(640, 420);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8,8));
        JPanel top = new JPanel(new GridBagLayout());
        top.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        GridBagConstraints gbc = new GridBagConstraints(); gbc.insets = new Insets(6,6,6,6); gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx=0; gbc.gridy=0; top.add(new JLabel("Name:"), gbc);
        txtName = new JTextField(18); gbc.gridx=1; top.add(txtName, gbc);

        gbc.gridx=0; gbc.gridy=1; top.add(new JLabel("Email:"), gbc);
        txtEmail = new JTextField(18); gbc.gridx=1; top.add(txtEmail, gbc);

        gbc.gridx=0; gbc.gridy=2; top.add(new JLabel("Department:"), gbc);
        txtDept = new JTextField(12); gbc.gridx=1; top.add(txtDept, gbc);

        JButton btnAdd = new JButton("Register Student"); gbc.gridx=0; gbc.gridy=3; gbc.gridwidth=2; top.add(btnAdd, gbc);

        model = new DefaultTableModel(new Object[]{"ID","Name","Email","Department"}, 0) {
            public boolean isCellEditable(int r,int c){ return false; }
        };
        JTable table = new JTable(model);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> addStudent());
        loadStudents();
    }

    private void addStudent() {
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String dept = txtDept.getText().trim();
        if (name.isEmpty()) { JOptionPane.showMessageDialog(this, "Name required."); return; }

        String sql = "INSERT INTO students (name, email, department) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, email.isEmpty()?null:email);
            ps.setString(3, dept.isEmpty()?null:dept);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Student registered.");
            txtName.setText(""); txtEmail.setText(""); txtDept.setText("");
            loadStudents();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void loadStudents() {
        model.setRowCount(0);
        String sql = "SELECT student_id, name, email, department FROM students";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{ rs.getInt("student_id"), rs.getString("name"), rs.getString("email"), rs.getString("department")});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading students: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}
