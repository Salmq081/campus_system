package org.example;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Tab 4: daily schedule + mock calendar import / export
class CalendarPanel extends RefreshablePanel {
    private JTextField dateField = new JTextField(tomorrow(), 8);
    private javax.swing.JCheckBox mineOnlyBox = new javax.swing.JCheckBox("Only my bookings");
    private DefaultTableModel model = newModel("Time", "Resource", "Booked by", "Status", "Purpose");
    private JTable table = new JTable(model);

    public CalendarPanel(User user) {
        super(user);
        setLayout(new BorderLayout(0, 12));
        mineOnlyBox.setOpaque(false);

        JButton prevButton = UiStyle.button("< Prev day");
        JButton showButton = UiStyle.primary("Show day");
        JButton nextButton = UiStyle.button("Next day >");
        JButton exportButton = UiStyle.button("Export my calendar");
        JButton importButton = UiStyle.button("Import events");
        add(toolbar(UiStyle.label("DAY (YYYY-MM-DD)"), dateField, prevButton, showButton, nextButton,
                mineOnlyBox, exportButton, importButton), BorderLayout.NORTH);
        add(styled(table), BorderLayout.CENTER);
        UiStyle.widths(table, 270, 190, 150, 110, 200);

        prevButton.addActionListener(e -> shiftDay(-1));
        showButton.addActionListener(e -> refresh());
        nextButton.addActionListener(e -> shiftDay(1));
        mineOnlyBox.addActionListener(e -> refresh());
        exportButton.addActionListener(e -> run(() -> exportCalendar()));
        importButton.addActionListener(e -> run(() -> importCalendar()));
    }

    private void shiftDay(int delta) {
        try {
            LocalDate day = LocalDate.parse(dateField.getText().trim()).plusDays(delta);
            dateField.setText(day.toString());
            refresh();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "The date must look like 2026-12-31.");
        }
    }

    @Override
    void refresh() {
        try {
            LocalDate day = LocalDate.parse(dateField.getText().trim());
            List<Reservation> today = new ArrayList<>();
            for (Reservation r : data.getReservations()) {
                if (!r.isActive() || !r.getSlot().getStart().toLocalDate().equals(day)) continue;
                if (mineOnlyBox.isSelected() && r.getUser() != user) continue;
                today.add(r);
            }
            today.sort((a, b) -> a.getSlot().getStart().compareTo(b.getSlot().getStart()));

            model.setRowCount(0);
            for (Reservation r : today) {
                model.addRow(new Object[]{r.getSlot(), r.getResource().getName(),
                        r.getUser().getName(), r.getStatus(), r.getPurpose()});
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "The date must look like 2026-12-31.");
        }
    }

    private void exportCalendar() {
        // admins export everything, other users export their own reservations
        List<Reservation> list = user.getRole() == Role.ADMIN ? data.getReservations() : data.getReservationsOf(user);
        String text = CalendarSync.export(list);
        try (FileWriter writer = new FileWriter("calendar_export.ics")) {
            writer.write(text);
        } catch (IOException e) {
            throw new IllegalStateException("Could not write the file: " + e.getMessage());
        }
        JTextArea area = new JTextArea(text, 15, 40);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Saved to calendar_export.ics", JOptionPane.INFORMATION_MESSAGE);
    }

    private void importCalendar() {
        // a mock "external calendar": one event per line
        String sample = "Study Room S1," + LocalDate.now().plusDays(3) + ",14,16,Group meeting\n"
                + "Study Room S2," + LocalDate.now().plusDays(3) + ",9,10,Exam revision\n"
                + "Study Room Z9," + LocalDate.now().plusDays(3) + ",9,10,Unknown room (will fail)\n";
        JTextArea area = new JTextArea(sample, 8, 50);
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel("CSV (resource,date,startHour,endHour,title) or iCalendar (.ics VEVENT blocks):"), BorderLayout.NORTH);
        panel.add(new JScrollPane(area), BorderLayout.CENTER);

        if (askOkCancel(panel, "Import calendar events")) {
            String report = CalendarSync.importEvents(user, area.getText());
            JTextArea result = new JTextArea(report, 8, 60);
            result.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(result), "Import result", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
