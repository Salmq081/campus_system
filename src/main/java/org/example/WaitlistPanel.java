package org.example;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

// Tab 3: my waitlist entries and my notifications
class WaitlistPanel extends RefreshablePanel {
    private DefaultTableModel model = newModel("Resource", "Time I am waiting for");
    private JTable table = new JTable(model);
    private List<WaitlistEntry> shown;
    private DefaultListModel<String> inboxModel = new DefaultListModel<>();
    private JCheckBox emailBox = new JCheckBox("Also send me emails");
    private JCheckBox smsBox = new JCheckBox("Also send me SMS");

    public WaitlistPanel(User user) {
        super(user);
        setLayout(new GridLayout(2, 1, 5, 5));

        // ----- waitlist (top) -----
        JPanel top = new JPanel(new BorderLayout());
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        top.add(new JScrollPane(table), BorderLayout.CENTER);
        JButton leaveButton = new JButton("Leave waitlist");
        JPanel leavePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leavePanel.add(leaveButton);
        top.add(leavePanel, BorderLayout.SOUTH);
        add(top);

        // ----- notifications (bottom) -----
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(new JScrollPane(new JList<>(inboxModel)), BorderLayout.CENTER);
        JPanel settings = new JPanel(new FlowLayout(FlowLayout.LEFT));
        settings.add(emailBox);
        settings.add(smsBox);
        bottom.add(settings, BorderLayout.SOUTH);
        add(bottom);

        leaveButton.addActionListener(e -> run(() -> data.getWaitlist().leave(selected(table, shown))));
        emailBox.addActionListener(e -> user.setEmailOn(emailBox.isSelected()));
        smsBox.addActionListener(e -> user.setSmsOn(smsBox.isSelected()));
    }

    @Override
    void refresh() {
        shown = data.getWaitlist().getEntriesOf(user);
        model.setRowCount(0);
        for (WaitlistEntry entry : shown) {
            model.addRow(new Object[]{entry.getResource().getName(), entry.getSlot()});
        }

        inboxModel.clear();
        for (String message : user.getNotifications()) {
            inboxModel.addElement(message);
        }
        emailBox.setSelected(user.isEmailOn());
        smsBox.setSelected(user.isSmsOn());
    }
}
