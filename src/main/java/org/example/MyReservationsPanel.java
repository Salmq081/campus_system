package org.example;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

// Tab 2: my reservations (check in, move, cancel)
class MyReservationsPanel extends RefreshablePanel {
    private DefaultTableModel model = newModel("ID", "Resource", "Time", "Status", "Waiting for", "Purpose");
    private JTable table = new JTable(model);
    private List<Reservation> shown;

    public MyReservationsPanel(User user) {
        super(user);
        setLayout(new BorderLayout(5, 5));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton checkInButton = new JButton("Check in");
        JButton modifyButton = new JButton("Change time");
        JButton cancelButton = new JButton("Cancel reservation");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(checkInButton);
        buttons.add(modifyButton);
        buttons.add(cancelButton);
        add(buttons, BorderLayout.SOUTH);

        checkInButton.addActionListener(e -> run(() -> data.getManager().checkIn(selected(table, shown))));
        cancelButton.addActionListener(e -> run(() -> data.getManager().cancel(selected(table, shown))));
        modifyButton.addActionListener(e -> run(() -> modify(selected(table, shown))));
    }

    @Override
    void refresh() {
        shown = data.getReservationsOf(user);
        model.setRowCount(0);
        for (Reservation r : shown) {
            model.addRow(new Object[]{r.getId(), r.getResource().getName(), r.getSlot(),
                    r.getStatus(), r.getNextCheck(), r.getPurpose()});
        }
    }

    private void modify(Reservation reservation) {
        JTextField dateField = new JTextField(reservation.getSlot().getStart().toLocalDate().toString());
        JComboBox<Integer> fromBox = hourBox(0, 23, reservation.getSlot().getStartHour());
        JComboBox<Integer> toBox = hourBox(1, 24, reservation.getSlot().getEndHour());

        boolean ok = askOkCancel(form(new String[]{"New date", "From hour", "To hour"},
                new JComponent[]{dateField, fromBox, toBox}), "Change time of #" + reservation.getId());
        if (ok) {
            data.getService().modify(reservation, readSlot(dateField, fromBox, toBox));
        }
    }
}
