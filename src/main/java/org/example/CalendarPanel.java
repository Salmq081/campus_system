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
    private DefaultTableModel model = newModel("Time", "Resource", "Booked by", "Status", "Purpose");
    private JTable table = new JTable(model);

    public CalendarPanel(User user) {
        super(user);
        setLayout(new BorderLayout(5, 5));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Day (yyyy-mm-dd):"));
        top.add(dateField);
        JButton showButton = new JButton("Show day");
        JButton exportButton = new JButton("Export my calendar");
        JButton importButton = new JButton("Import events");
        top.add(showButton);
        top.add(exportButton);
        top.add(importButton);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        showButton.addActionListener(e -> refresh());
        exportButton.addActionListener(e -> run(() -> exportCalendar()));
        importButton.addActionListener(e -> run(() -> importCalendar()));
    }

    @Override
    void refresh() {
        try {
            LocalDate day = LocalDate.parse(dateField.getText().trim());
            List<Reservation> today = new ArrayList<>();
            for (Reservation r : data.getReservations()) {
                if (r.isActive() && r.getSlot().getStart().toLocalDate().equals(day)) {
                    today.add(r);
                }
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
        panel.add(new JLabel("Format: resource,date,startHour,endHour,title"), BorderLayout.NORTH);
        panel.add(new JScrollPane(area), BorderLayout.CENTER);

        if (askOkCancel(panel, "Import calendar events")) {
            String report = CalendarSync.importEvents(user, area.getText());
            JTextArea result = new JTextArea(report, 8, 60);
            result.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(result), "Import result", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
