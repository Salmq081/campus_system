package org.example;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.time.LocalDateTime;

// Login window: a centred card on a coloured background
class LoginFrame extends JFrame {
    private JTextField usernameField = new JTextField();
    private JPasswordField passwordField = new JPasswordField();

    public LoginFrame() {
        super("Campus Reservation System - Login");

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(UiStyle.SIDEBAR);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UiStyle.SURFACE);
        card.setBorder(UiStyle.padding(30, 34, 28, 34));
        card.setPreferredSize(new Dimension(400, 470));

        JLabel title = new JLabel("Welcome back");
        title.setFont(UiStyle.font(Font.BOLD, 24f));
        title.setForeground(UiStyle.TEXT);
        title.setAlignmentX(LEFT_ALIGNMENT);
        JLabel subtitle = new JLabel("Log in to reserve rooms and equipment");
        subtitle.setFont(UiStyle.font(Font.PLAIN, 13f));
        subtitle.setForeground(UiStyle.MUTED);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        subtitle.setBorder(UiStyle.padding(4, 0, 22, 0));

        JLabel userLabel = UiStyle.label("USERNAME");
        userLabel.setAlignmentX(LEFT_ALIGNMENT);
        JLabel passLabel = UiStyle.label("PASSWORD");
        passLabel.setAlignmentX(LEFT_ALIGNMENT);
        styleField(usernameField);
        styleField(passwordField);

        JButton loginButton = UiStyle.primary("Log in");
        loginButton.setAlignmentX(LEFT_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        card.add(title);
        card.add(subtitle);
        card.add(userLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(14));
        card.add(passLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(20));
        card.add(loginButton);
        card.add(Box.createVerticalStrut(22));
        card.add(demoAccounts());
        root.add(card, new GridBagConstraints());
        add(root, BorderLayout.CENTER);

        loginButton.addActionListener(e -> login());
        getRootPane().setDefaultButton(loginButton); // Enter key logs in

        setSize(640, 600);
        setMinimumSize(new Dimension(480, 560));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
        usernameField.requestFocusInWindow();
    }

    private void styleField(JTextField field) {
        field.setAlignmentX(LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setPreferredSize(new Dimension(100, 38));
        field.setFont(UiStyle.font(Font.PLAIN, 14f));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiStyle.BORDER), UiStyle.padding(0, 10, 0, 10)));
    }

    // small grey box that lists the demo accounts
    private JPanel demoAccounts() {
        JPanel box = new JPanel(new BorderLayout());
        box.setBackground(new Color(0xF3F5F9));
        box.setBorder(UiStyle.padding(10, 12, 10, 12));
        box.setAlignmentX(LEFT_ALIGNMENT);
        JLabel text = new JLabel("<html><b>Demo accounts</b> (password 1234)<br>"
                + "admin &middot; sara (trained student) &middot; omar (no training)<br>"
                + "hana (faculty) &middot; mona (staff)</html>");
        text.setForeground(UiStyle.MUTED);
        text.setFont(UiStyle.font(Font.PLAIN, 12f));
        box.add(text, BorderLayout.CENTER);
        return box;
    }

    private void login() {
        String password = new String(passwordField.getPassword());
        User user = CampusData.getInstance().login(usernameField.getText().trim(), password);
        if (user == null) {
            JOptionPane.showMessageDialog(this, "Wrong username or password.", "Login failed", JOptionPane.WARNING_MESSAGE);
        } else {
            // bookings that nobody used are released whenever somebody logs in
            CampusData.getInstance().getManager().releaseUnused(LocalDateTime.now());
            dispose();
            new MainFrame(user);
        }
    }
}
