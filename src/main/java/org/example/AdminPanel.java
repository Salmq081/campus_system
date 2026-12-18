package org.example;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

// Tab 6 (admin): approve / reject / cancel requests and record no-shows
class AdminPanel extends RefreshablePanel {
    private DefaultTableModel model = newModel("ID", "User", "Resource", "Time", "Purpose", "Status", "Next check");
    private JTable table = new JTable(model);
    private List<Reservation> shown;

    public AdminPanel(User user) {
        super(user);
        setLayout(new BorderLayout(0, 12));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(styled(table), BorderLayout.CENTER);
        UiStyle.widths(table, 45, 140, 175, 235, 160, 100, 135);

        JButton approveButton = UiStyle.primary("Pass next check / approve");
        JButton rejectButton = UiStyle.danger("Reject");
        JButton cancelButton = UiStyle.danger("Cancel reservation");
        JButton noShowButton = UiStyle.button("Mark as no-show (release)");
        JButton releaseButton = UiStyle.button("Release unused reservations");
        add(toolbar(approveButton, rejectButton, cancelButton, noShowButton, releaseButton),
                BorderLayout.SOUTH);

        approveButton.addActionListener(e -> run(() -> data.getManager().approve(selected(table, shown))));
        rejectButton.addActionListener(e -> run(() -> data.getManager().reject(selected(table, shown))));
        cancelButton.addActionListener(e -> run(() -> data.getManager().cancel(selected(table, shown))));
        noShowButton.addActionListener(e -> run(() -> data.getManager().markNoShow(selected(table, shown))));
        releaseButton.addActionListener(e -> run(() -> releaseUnusedDialog()));
    }

    @Override
    void refresh() {
        shown = data.getReservations();
        model.setRowCount(0);
        for (Reservation r : shown) {
            model.addRow(new Object[]{r.getId(), r.getUser().getName(), r.getResource().getName(),
                    r.getSlot(), r.getPurpose(), r.getStatus(), r.getNextCheck()});
        }
    }

    private void releaseUnusedDialog() {
        LocalDateTime now = LocalDateTime.now();
        JTextField dateField = new JTextField(now.toLocalDate().toString());
        JComboBox<Integer> hourBox = hourBox(0, 23, now.getHour());
        JComboBox<Integer> minuteBox = hourBox(0, 59, now.getMinute());

        boolean ok = askOkCancel(form(
                new String[]{"Reference date (YYYY-MM-DD)", "Hour (0-23)", "Minute (0-59)"},
                new JComponent[]{dateField, hourBox, minuteBox}),
                "Release overdue unchecked-in reservations");
        if (!ok) return;

        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            LocalDateTime checkAt = date.atTime((Integer) hourBox.getSelectedItem(),
                    (Integer) minuteBox.getSelectedItem());
            int count = data.getManager().releaseUnusedCount(checkAt);
            showInfo("Released " + count + " overdue reservation(s) as of "
                    + date + " " + String.format("%02d:%02d", checkAt.getHour(), checkAt.getMinute()) + ".");
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("The date must look like 2026-12-31.");
        }
    }
}
