package org.example;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDateTime;

// Login window
class LoginFrame extends JFrame {
    private JTextField usernameField = new JTextField();
    private JPasswordField passwordField = new JPasswordField();

    public LoginFrame() {
        super("Campus Reservation System - Login");

        JPanel form = new JPanel(new GridLayout(2, 2, 5, 5));
        form.add(new JLabel("Username:"));
        form.add(usernameField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);

        JButton loginButton = new JButton("Log in");
        JLabel hint = new JLabel("<html>Demo accounts (password 1234):<br>"
                + "admin (Admin), sara (Student, trained), omar (Student, no training),<br>"
                + "hana (Faculty), mona (Staff)</html>");

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));
        center.add(form, BorderLayout.NORTH);
        center.add(hint, BorderLayout.CENTER);
        center.add(loginButton, BorderLayout.SOUTH);
        add(center);

        loginButton.addActionListener(e -> login());
        getRootPane().setDefaultButton(loginButton); // Enter key logs in

        pack();
        setSize(420, getHeight());
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void login() {
        String password = new String(passwordField.getPassword());
        User user = CampusData.getInstance().login(usernameField.getText().trim(), password);
        if (user == null) {
            JOptionPane.showMessageDialog(this, "Wrong username or password.");
        } else {
            // bookings that nobody used are released whenever somebody logs in
            CampusData.getInstance().getManager().releaseUnused(LocalDateTime.now());
            dispose();
            new MainFrame(user);
        }
    }
}
