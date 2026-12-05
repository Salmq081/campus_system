package org.example;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDateTime;
import java.util.List;

// Tab 6 (admin): approve / reject requests and record no-shows
class AdminPanel extends RefreshablePanel {
    private DefaultTableModel model = newModel("ID", "User", "Resource", "Time", "Status", "Next check");
    private JTable table = new JTable(model);
    private List<Reservation> shown;

    public AdminPanel(User user) {
        super(user);
        setLayout(new BorderLayout(0, 12));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(styled(table), BorderLayout.CENTER);
        UiStyle.widths(table, 45, 150, 190, 270, 100, 140);

        JButton approveButton = UiStyle.primary("Pass next check / approve");
        JButton rejectButton = UiStyle.danger("Reject");
        JButton noShowButton = UiStyle.button("Mark as no-show (release)");
        JButton releaseButton = UiStyle.button("Release unused reservations");
        add(toolbar(approveButton, rejectButton, noShowButton, releaseButton), BorderLayout.SOUTH);

        approveButton.addActionListener(e -> run(() -> data.getManager().approve(selected(table, shown))));
        rejectButton.addActionListener(e -> run(() -> data.getManager().reject(selected(table, shown))));
        noShowButton.addActionListener(e -> run(() -> data.getManager().markNoShow(selected(table, shown))));
        releaseButton.addActionListener(e -> run(() -> data.getManager().releaseUnused(LocalDateTime.now())));
    }

    @Override
    void refresh() {
        shown = data.getReservations();
        model.setRowCount(0);
        for (Reservation r : shown) {
            model.addRow(new Object[]{r.getId(), r.getUser().getName(), r.getResource().getName(),
                    r.getSlot(), r.getStatus(), r.getNextCheck()});
        }
    }
}
