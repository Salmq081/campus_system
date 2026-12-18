package org.example;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;

// Tab 7 (admin): utilization and frequent cancellations
class ReportsPanel extends RefreshablePanel {
    private JTextField dateField = new JTextField(tomorrow(), 8);
    private DefaultTableModel model = newModel("Resource", "Type", "Confirmed bookings", "Cancelled",
            "No-shows", "Booked on that day", "Utilization on that day");
    private JTable table = new JTable(model);
    private JTextArea cancellations = new JTextArea(4, 40);

    public ReportsPanel(User user) {
        super(user);
        setLayout(new BorderLayout(0, 12));

        JButton prevButton = UiStyle.button("< Prev day");
        JButton button = UiStyle.primary("Update report");
        JButton nextButton = UiStyle.button("Next day >");
        add(toolbar(UiStyle.label("DAY (YYYY-MM-DD)"), dateField, prevButton, button, nextButton), BorderLayout.NORTH);
        add(styled(table), BorderLayout.CENTER);
        UiStyle.widths(table, 170, 100, 130, 90, 90, 130, 150);

        cancellations.setEditable(false);
        cancellations.setBorder(UiStyle.padding(8, 10, 8, 10));
        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        bottom.add(UiStyle.label("FREQUENT CANCELLATIONS (2 OR MORE)"), BorderLayout.NORTH);
        bottom.add(UiStyle.scroll(cancellations), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        prevButton.addActionListener(e -> shiftDay(-1));
        button.addActionListener(e -> refresh());
        nextButton.addActionListener(e -> shiftDay(1));
    }

    private void shiftDay(int delta) {
        try {
            LocalDate day = LocalDate.parse(dateField.getText().trim()).plusDays(delta);
            dateField.setText(day.toString());
            refresh();
        } catch (Exception e) {
            showError(new IllegalArgumentException("The date must look like 2026-12-31."));
        }
    }

    @Override
    void refresh() {
        try {
            LocalDate day = LocalDate.parse(dateField.getText().trim());
            model.setRowCount(0);
            for (String[] row : Reports.utilization(day)) {
                model.addRow(row);
            }
            cancellations.setText(Reports.frequentCancellations(2));
        } catch (Exception e) {
            showError(new IllegalArgumentException("The date must look like 2026-12-31."));
        }
    }
}
