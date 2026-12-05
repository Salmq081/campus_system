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
        setLayout(new BorderLayout(5, 5));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Day (yyyy-mm-dd):"));
        top.add(dateField);
        JButton button = new JButton("Update report");
        top.add(button);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        cancellations.setEditable(false);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(new JLabel("Frequent cancellations (2 or more):"), BorderLayout.NORTH);
        bottom.add(new JScrollPane(cancellations), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        button.addActionListener(e -> refresh());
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
