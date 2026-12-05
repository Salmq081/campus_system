package org.example;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

// Base class of every tab: holds the logged-in user and a few small helpers
abstract class RefreshablePanel extends JPanel {
    protected User user;
    protected CampusData data = CampusData.getInstance();

    public RefreshablePanel(User user) {
        this.user = user;
        setOpaque(false);
    }

    // a white bar with filters or buttons (wraps to more rows when the window is narrow)
    protected static JPanel toolbar(JComponent... items) {
        JPanel bar = UiStyle.card(new UiStyle.WrapLayout(java.awt.FlowLayout.LEFT, 10, 8));
        for (JComponent item : items) {
            bar.add(item);
        }
        return bar;
    }

    // a label with its field kept together, so a wrapping toolbar never separates them
    protected static JPanel labeled(String text, JComponent field) {
        JPanel pair = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 0));
        pair.setOpaque(false);
        pair.add(UiStyle.label(text));
        pair.add(field);
        return pair;
    }

    // a table with the common look, wrapped in a scroll pane
    protected static JScrollPane styled(JTable table) {
        UiStyle.styleTable(table);
        return UiStyle.scroll(table);
    }

    // reload the data shown in the tab
    abstract void refresh();

    // runs an action, shows an error message if a rule is broken, then reloads the tab
    protected void run(Runnable action) {
        try {
            action.run();
        } catch (Exception e) {
            showError(e);
        }
        refresh();
    }

    protected void showError(Exception e) {
        String message = e.getMessage() == null ? e.toString() : e.getMessage();
        JOptionPane.showMessageDialog(this, message, "Cannot do that", JOptionPane.WARNING_MESSAGE);
    }

    protected void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Done", JOptionPane.INFORMATION_MESSAGE);
    }

    // table that the user cannot edit
    protected DefaultTableModel newModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    // the object that belongs to the selected table row
    protected <T> T selected(JTable table, List<T> shown) {
        int row = table.getSelectedRow();
        if (row < 0) {
            throw new IllegalArgumentException("Please select a row first.");
        }
        return shown.get(row);
    }

    protected static JComboBox<Integer> hourBox(int from, int to, int selected) {
        JComboBox<Integer> box = new JComboBox<>();
        for (int h = from; h <= to; h++) {
            box.addItem(h);
        }
        box.setSelectedItem(selected);
        return box;
    }

    protected static String tomorrow() {
        return LocalDate.now().plusDays(1).toString();
    }

    protected TimeSlot readSlot(JTextField dateField, JComboBox<Integer> fromBox, JComboBox<Integer> toBox) {
        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            return TimeSlot.of(date, (Integer) fromBox.getSelectedItem(), (Integer) toBox.getSelectedItem());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("The date must look like 2026-12-31.");
        }
    }

    // two-column form (label, field) used inside dialogs
    protected JPanel form(String[] labels, JComponent[] fields) {
        JPanel panel = new JPanel(new GridLayout(labels.length, 2, 10, 10));
        panel.setBorder(UiStyle.padding(4, 4, 4, 4));
        for (int i = 0; i < labels.length; i++) {
            panel.add(new JLabel(labels[i]));
            panel.add(fields[i]);
        }
        return panel;
    }

    protected boolean askOkCancel(JPanel form, String title) {
        return JOptionPane.showConfirmDialog(this, form, title, JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION;
    }
}
