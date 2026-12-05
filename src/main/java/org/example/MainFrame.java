package org.example;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;

// The main window shown after login
class MainFrame extends JFrame {

    public MainFrame(User user) {
        super("Campus Reservation System");

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Search & Book", new SearchPanel(user));
        tabs.addTab("My Reservations", new MyReservationsPanel(user));
        tabs.addTab("Waitlist & Notifications", new WaitlistPanel(user));
        tabs.addTab("Calendar", new CalendarPanel(user));
        tabs.addTab("Catalog", new CatalogPanel(user));
        if (user.getRole() == Role.ADMIN) {
            tabs.addTab("Approvals (Admin)", new AdminPanel(user));
            tabs.addTab("Reports (Admin)", new ReportsPanel(user));
        }

        // load every tab once, and reload a tab each time it is opened
        for (int i = 0; i < tabs.getTabCount(); i++) {
            ((RefreshablePanel) tabs.getComponentAt(i)).refresh();
        }
        tabs.addChangeListener(e -> ((RefreshablePanel) tabs.getSelectedComponent()).refresh());

        JPanel header = new JPanel(new BorderLayout());
        header.add(new JLabel("  Logged in as: " + user), BorderLayout.WEST);
        JButton logoutButton = new JButton("Log out");
        header.add(logoutButton, BorderLayout.EAST);
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        setSize(1100, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }
}
