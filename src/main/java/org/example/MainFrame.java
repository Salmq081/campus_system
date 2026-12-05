package org.example;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

// The main window shown after login: dark sidebar on the left, the selected page on the right
class MainFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final List<NavItem> navItems = new ArrayList<>();
    private final JLabel pageTitle = new JLabel();

    public MainFrame(User user) {
        super("Campus Reservation System");

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UiStyle.SIDEBAR);
        sidebar.setBorder(UiStyle.padding(18, 12, 18, 12));
        sidebar.setPreferredSize(new Dimension(220, 100));

        JLabel brand = new JLabel("Campus Reservations");
        brand.setForeground(Color.WHITE);
        brand.setFont(UiStyle.font(Font.BOLD, 16f));
        brand.setBorder(UiStyle.padding(0, 8, 0, 0));
        brand.setAlignmentX(LEFT_ALIGNMENT);
        JLabel brandSub = new JLabel("Facilities & equipment");
        brandSub.setForeground(new Color(0x8FA0C4));
        brandSub.setFont(UiStyle.font(Font.PLAIN, 12f));
        brandSub.setBorder(UiStyle.padding(2, 8, 18, 0));
        brandSub.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(brand);
        sidebar.add(brandSub);

        addPage(sidebar, "Search & Book", "Find a free room or piece of equipment and book it", new SearchPanel(user));
        addPage(sidebar, "My Reservations", "Check in, change the time or cancel your bookings", new MyReservationsPanel(user));
        addPage(sidebar, "Waitlist & Notifications", "Slots you are waiting for and your messages", new WaitlistPanel(user));
        addPage(sidebar, "Calendar", "Daily schedule, export and import", new CalendarPanel(user));
        addPage(sidebar, "Catalog", "Buildings, floors, rooms and equipment", new CatalogPanel(user));
        if (user.getRole() == Role.ADMIN) {
            sidebar.add(Box.createVerticalStrut(14));
            JLabel adminLabel = new JLabel("ADMIN");
            adminLabel.setForeground(new Color(0x6F82AB));
            adminLabel.setFont(UiStyle.font(Font.BOLD, 11f));
            adminLabel.setBorder(UiStyle.padding(0, 10, 6, 0));
            adminLabel.setAlignmentX(LEFT_ALIGNMENT);
            sidebar.add(adminLabel);
            addPage(sidebar, "Approvals", "Approve or reject requests and release unused bookings", new AdminPanel(user));
            addPage(sidebar, "Reports", "Utilization and frequent cancellations", new ReportsPanel(user));
        }

        // load every page once; a page is reloaded each time it is opened
        for (NavItem item : navItems) {
            item.page.refresh();
        }

        sidebar.add(Box.createVerticalGlue());

        // user box at the bottom of the sidebar
        JPanel userBox = new JPanel(new BorderLayout(0, 8));
        userBox.setOpaque(false);
        userBox.setAlignmentX(LEFT_ALIGNMENT);
        userBox.setBorder(UiStyle.padding(0, 8, 0, 0));
        JLabel who = new JLabel("<html><b>" + user.getName() + "</b><br><span style='color:#8FA0C4'>"
                + user.getRole() + "</span></html>");
        who.setForeground(Color.WHITE);
        userBox.add(who, BorderLayout.NORTH);
        JButton logoutButton = UiStyle.button("Log out");
        userBox.add(logoutButton, BorderLayout.SOUTH);
        userBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        sidebar.add(userBox);
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        // right side: page title + page
        pageTitle.setFont(UiStyle.font(Font.BOLD, 20f));
        pageTitle.setForeground(UiStyle.TEXT);
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(UiStyle.BACKGROUND);
        right.setBorder(UiStyle.padding(18, 22, 18, 22));
        right.add(pageTitle, BorderLayout.NORTH);
        pageTitle.setBorder(UiStyle.padding(0, 0, 12, 0));
        content.setOpaque(false);
        right.add(content, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);

        select(navItems.get(0));

        setSize(1360, 780);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void addPage(JPanel sidebar, String name, String subtitle, RefreshablePanel page) {
        page.setOpaque(false);
        content.add(page, name);
        NavItem item = new NavItem(name, subtitle, page);
        navItems.add(item);
        item.setAlignmentX(LEFT_ALIGNMENT);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        sidebar.add(item);
        sidebar.add(Box.createVerticalStrut(4));
        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                select(item);
            }
        });
    }

    private void select(NavItem chosen) {
        for (NavItem item : navItems) {
            item.setActive(item == chosen);
        }
        pageTitle.setText("<html>" + chosen.name + "<br><span style='font-size:11px;font-weight:normal;color:#6B7280'>"
                + chosen.subtitle + "</span></html>");
        cards.show(content, chosen.name);
        chosen.page.refresh();
    }

    // one entry of the sidebar
    private static class NavItem extends JPanel {
        final String name;
        final String subtitle;
        final RefreshablePanel page;
        private boolean active;
        private boolean hover;

        NavItem(String name, String subtitle, RefreshablePanel page) {
            this.name = name;
            this.subtitle = subtitle;
            this.page = page;
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 8));
            setLayout(new BorderLayout());
            JLabel text = new JLabel(name);
            text.setForeground(new Color(0xDCE4F5));
            text.setFont(UiStyle.font(Font.PLAIN, 13f));
            add(text, BorderLayout.CENTER);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        void setActive(boolean active) {
            this.active = active;
            JLabel text = (JLabel) getComponent(0);
            text.setForeground(active ? Color.WHITE : new Color(0xDCE4F5));
            text.setFont(UiStyle.font(active ? Font.BOLD : Font.PLAIN, 13f));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setColor(UiStyle.ACCENT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            } else if (hover) {
                g2.setColor(UiStyle.SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
