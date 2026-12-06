package airline.ticket.reservation.system.ui;

import airline.ticket.reservation.system.AppContext;
import airline.ticket.reservation.system.persistence.DataAccessException;
import javax.swing.*;
import java.awt.*;

public class AdminLoginDialog extends JDialog {
    private JTextField empIdField;
    private JPasswordField passwordField;
    private boolean succeeded;
    private final AppContext app;

    public AdminLoginDialog(Frame parent, AppContext app) {
        super(parent, "Admin Login", true);
        this.app = app;
        setLayout(new BorderLayout());

        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Employee ID:"));
        empIdField = new JTextField(15);
        panel.add(empIdField);

        panel.add(new JLabel("Password:"));
        passwordField = new JPasswordField(15);
        panel.add(passwordField);

        add(panel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        JButton loginBtn = new JButton("Login");
        JButton cancelBtn = new JButton("Cancel");

        btnPanel.add(loginBtn);
        btnPanel.add(cancelBtn);
        add(btnPanel, BorderLayout.SOUTH);

        loginBtn.addActionListener(e -> {
            if (authenticate(empIdField.getText().trim(), new String(passwordField.getPassword()))) {
                succeeded = true;
               // JOptionPane.showMessageDialog(AdminLoginDialog.this, "Login successful!");
                dispose();
            } else {
                succeeded = false;
                JOptionPane.showMessageDialog(AdminLoginDialog.this, "Invalid Employee ID or Password", "Login Failed", JOptionPane.ERROR_MESSAGE);
                empIdField.setText("");
                passwordField.setText("");
                empIdField.requestFocus();
            }
        });

        cancelBtn.addActionListener(e -> {
            succeeded = false;
            dispose();
        });

        pack();
        setLocationRelativeTo(parent);
    }

    private boolean authenticate(String empId, String password) {
        try {
            return app.auth().adminLogin(empId, password);
        } catch (DataAccessException e) {
            JOptionPane.showMessageDialog(this, "Database connection error", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public boolean isSucceeded() {
        return succeeded;
    }
}
