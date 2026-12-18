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
    private DefaultTableModel model = newModel("Resource", "Time I am waiting for", "Queue position");
    private JTable table = new JTable(model);
    private List<WaitlistEntry> shown;
    private DefaultListModel<String> inboxModel = new DefaultListModel<>();
    private JCheckBox emailBox = new JCheckBox("Also send me emails");
    private JCheckBox smsBox = new JCheckBox("Also send me SMS");

    public WaitlistPanel(User user) {
        super(user);
        setLayout(new GridLayout(2, 1, 0, 14));
        emailBox.setOpaque(false);
        smsBox.setOpaque(false);

        // ----- waitlist (top) -----
        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        top.add(UiStyle.label("MY WAITLIST"), BorderLayout.NORTH);
        top.add(styled(table), BorderLayout.CENTER);
        JButton leaveButton = UiStyle.danger("Leave waitlist");
        top.add(toolbar(leaveButton), BorderLayout.SOUTH);
        add(top);

        // ----- notifications (bottom) -----
        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        JList<String> inbox = new JList<>(inboxModel);
        inbox.setFixedCellHeight(30);
        inbox.setBorder(UiStyle.padding(0, 8, 0, 8));
        bottom.add(UiStyle.label("NOTIFICATIONS"), BorderLayout.NORTH);
        bottom.add(UiStyle.scroll(inbox), BorderLayout.CENTER);
        bottom.add(toolbar(emailBox, smsBox), BorderLayout.SOUTH);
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
            int pos = data.getWaitlist().getQueuePosition(entry);
            model.addRow(new Object[]{entry.getResource().getName(), entry.getSlot(), "#" + pos});
        }

        inboxModel.clear();
        for (String message : user.getNotifications()) {
            inboxModel.addElement(message);
        }
        emailBox.setSelected(user.isEmailOn());
        smsBox.setSelected(user.isSmsOn());
    }
}
