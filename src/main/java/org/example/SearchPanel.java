package org.example;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

// Tab 1: filter resources, see their availability and book one
class SearchPanel extends RefreshablePanel {
    private JComboBox<String> typeBox = new JComboBox<>(
            new String[]{"Any", "Study Room", "Laboratory", "Meeting Room", "Equipment"});
    private JSpinner capacityBox = new JSpinner(new SpinnerNumberModel(1, 1, 500, 1));
    private JCheckBox accessibleBox = new JCheckBox("Accessible");
    private JTextField featureField = new JTextField(10);
    private JTextField dateField = new JTextField(tomorrow(), 8);
    private JComboBox<Integer> fromBox = hourBox(0, 23, 9);
    private JComboBox<Integer> toBox = hourBox(1, 24, 11);
    private JCheckBox freeOnlyBox = new JCheckBox("Only free");
    private JTextField purposeField = new JTextField("Study session", 15);

    private DefaultTableModel model = newModel("Name", "Type", "Location", "Capacity", "Accessible",
            "Features", "Open hours", "Approval", "Status at this time", "Can I book?");
    private JTable table = new JTable(model);
    private List<Resource> shown = new ArrayList<>();

    public SearchPanel(User user) {
        super(user);
        setLayout(new BorderLayout(5, 5));

        // ----- filters -----
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.add(new JLabel("Type:"));
        row1.add(typeBox);
        row1.add(new JLabel("Min capacity:"));
        row1.add(capacityBox);
        row1.add(accessibleBox);
        row1.add(new JLabel("Feature / equipment:"));
        row1.add(featureField);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.add(new JLabel("Date (yyyy-mm-dd):"));
        row2.add(dateField);
        row2.add(new JLabel("From:"));
        row2.add(fromBox);
        row2.add(new JLabel("To:"));
        row2.add(toBox);
        row2.add(freeOnlyBox);
        JButton searchButton = new JButton("Search");
        row2.add(searchButton);

        JPanel filters = new JPanel(new GridLayout(2, 1));
        filters.add(row1);
        filters.add(row2);
        add(filters, BorderLayout.NORTH);

        // ----- results -----
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] widths = {130, 90, 210, 60, 70, 200, 80, 140, 130, 260};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ----- booking -----
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(new JLabel("Purpose:"));
        bottom.add(purposeField);
        JButton bookButton = new JButton("Book selected resource");
        bottom.add(bookButton);
        add(bottom, BorderLayout.SOUTH);

        searchButton.addActionListener(e -> refresh());
        bookButton.addActionListener(e -> book());
    }

    @Override
    void refresh() {
        try {
            TimeSlot slot = readSlot(dateField, fromBox, toBox);
            String type = (String) typeBox.getSelectedItem();
            int minCapacity = (Integer) capacityBox.getValue();
            String feature = featureField.getText().trim();

            shown.clear();
            model.setRowCount(0);
            for (Resource r : data.getAllResources()) {
                if (!type.equals("Any") && !r.getType().equals(type)) continue;
                if (r.getCapacity() < minCapacity) continue;
                if (accessibleBox.isSelected() && !r.isAccessible()) continue;
                if (!feature.isEmpty() && !r.hasFeature(feature)) continue;

                String status = data.getManager().findSlotProblem(r, slot, null);
                if (status == null) status = "Free";
                if (freeOnlyBox.isSelected() && !status.equals("Free")) continue;

                String eligible = data.getService().checkEligibility(user, r, slot);
                if (eligible == null) eligible = "Yes";

                shown.add(r);
                model.addRow(new Object[]{r.getName(), r.getType(), r.getLocationPath(), r.getCapacity(),
                        r.isAccessible() ? "Yes" : "No", r.getFeaturesText(),
                        r.getOpenHour() + ":00-" + r.getCloseHour() + ":00",
                        r.getApprovalPolicy().getName(), status, eligible});
            }
        } catch (Exception e) {
            showError(e);
        }
    }

    private void book() {
        try {
            Resource resource = selected(table, shown);
            TimeSlot slot = readSlot(dateField, fromBox, toBox);
            try {
                Reservation r = data.getService().book(user, resource, slot, purposeField.getText().trim());
                if (r.getStatus().equals("Confirmed")) {
                    showInfo("Reservation #" + r.getId() + " is confirmed.");
                } else {
                    showInfo("Request #" + r.getId() + " was sent. It is waiting for: " + r.getNextCheck() + ".");
                }
            } catch (BookingException e) {
                boolean eligible = data.getService().checkEligibility(user, resource, slot) == null;
                if (eligible && data.getManager().hasConflict(resource, slot, null)) {
                    int answer = JOptionPane.showConfirmDialog(this,
                            e.getMessage() + "\nDo you want to join the waitlist for this time?",
                            "Slot taken", JOptionPane.YES_NO_OPTION);
                    if (answer == JOptionPane.YES_OPTION) {
                        data.getWaitlist().join(user, resource, slot);
                        showInfo("You are on the waitlist. You will be notified if the slot opens.");
                    }
                } else {
                    throw e;
                }
            }
        } catch (Exception e) {
            showError(e);
        }
        refresh();
    }
}
