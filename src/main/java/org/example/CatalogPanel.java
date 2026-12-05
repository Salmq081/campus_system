package org.example;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.SpinnerNumberModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;

// Tab 5: the campus tree (composite). Administrators can also edit it.
class CatalogPanel extends RefreshablePanel {
    private JTree tree = new JTree();
    private JTextArea details = new JTextArea();

    public CatalogPanel(User user) {
        super(user);
        setLayout(new BorderLayout(5, 5));

        details.setEditable(false);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(tree), new JScrollPane(details));
        split.setDividerLocation(300);
        add(split, BorderLayout.CENTER);

        tree.addTreeSelectionListener(e -> showDetails());

        // only administrators get the edit buttons
        if (user.getRole() == Role.ADMIN) {
            JButton addLocationButton = new JButton("Add building / floor");
            JButton renameButton = new JButton("Rename selected");
            JButton deleteButton = new JButton("Delete selected");
            JButton addResourceButton = new JButton("Add room / equipment");
            JButton editButton = new JButton("Edit resource");
            JButton typeButton = new JButton("Change type");
            JButton maintenanceButton = new JButton("Add maintenance period");
            JButton removeMaintenanceButton = new JButton("Remove maintenance period");

            JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
            row1.add(addLocationButton);
            row1.add(renameButton);
            row1.add(deleteButton);
            JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
            row2.add(addResourceButton);
            row2.add(editButton);
            row2.add(typeButton);
            row2.add(maintenanceButton);
            row2.add(removeMaintenanceButton);
            JPanel buttons = new JPanel(new GridLayout(2, 1));
            buttons.add(row1);
            buttons.add(row2);
            add(buttons, BorderLayout.SOUTH);

            addLocationButton.addActionListener(e -> run(() -> addLocation()));
            renameButton.addActionListener(e -> run(() -> rename()));
            deleteButton.addActionListener(e -> run(() -> deleteSelected()));
            addResourceButton.addActionListener(e -> run(() -> addResource()));
            editButton.addActionListener(e -> run(() -> editResource()));
            typeButton.addActionListener(e -> run(() -> changeType()));
            maintenanceButton.addActionListener(e -> run(() -> addMaintenance()));
            removeMaintenanceButton.addActionListener(e -> run(() -> removeMaintenance()));
        }
    }

    @Override
    void refresh() {
        tree.setModel(new DefaultTreeModel(buildTree(data.getRoot())));
        for (int i = 0; i < tree.getRowCount(); i++) {
            tree.expandRow(i);
        }
        details.setText("Select a building, floor, room or piece of equipment.");
    }

    // turns the composite structure into Swing tree nodes
    private DefaultMutableTreeNode buildTree(CampusNode node) {
        DefaultMutableTreeNode treeNode = new DefaultMutableTreeNode(node);
        for (CampusNode child : node.getChildren()) {
            treeNode.add(buildTree(child));
        }
        return treeNode;
    }

    private CampusNode selectedNode() {
        DefaultMutableTreeNode treeNode = (DefaultMutableTreeNode) tree.getLastSelectedPathComponent();
        if (treeNode == null) {
            throw new IllegalArgumentException("Please select an item in the tree first.");
        }
        return (CampusNode) treeNode.getUserObject();
    }

    // a building or floor (something that can contain other items)
    private CampusNode selectedLocation() {
        CampusNode node = selectedNode();
        if (node.isLeaf()) {
            throw new IllegalArgumentException("Please select a building or a floor.");
        }
        return node;
    }

    private Resource selectedResource() {
        CampusNode node = selectedNode();
        if (!node.isLeaf()) {
            throw new IllegalArgumentException("Please select a room or a piece of equipment.");
        }
        return (Resource) node;
    }

    private void showDetails() {
        DefaultMutableTreeNode treeNode = (DefaultMutableTreeNode) tree.getLastSelectedPathComponent();
        if (treeNode == null) return;
        details.setText(((CampusNode) treeNode.getUserObject()).getDetails());
    }

    // ---------- administrator actions ----------
    private void addLocation() {
        CampusNode parent = selectedLocation();
        String name = JOptionPane.showInputDialog(this, "Name of the new building / floor:");
        if (name != null && !name.trim().isEmpty()) {
            parent.add(new Location(name.trim()));
        }
    }

    // works for every kind of node (building, floor, room, equipment)
    private void rename() {
        CampusNode node = selectedNode();
        String name = JOptionPane.showInputDialog(this, "New name:", node.getName());
        if (name == null || name.trim().isEmpty()) return;
        name = name.trim();
        if (node.isLeaf() && !name.equalsIgnoreCase(node.getName()) && data.findResource(name) != null) {
            throw new IllegalArgumentException("A resource with this name already exists.");
        }
        node.setName(name);
    }

    // a building / floor is deleted together with everything inside it
    private void deleteSelected() {
        CampusNode node = selectedNode();
        if (node.getParent() == null) {
            throw new IllegalArgumentException("The campus itself cannot be deleted.");
        }
        for (Resource r : node.getResources()) {
            if (data.hasActiveReservation(r)) {
                throw new IllegalArgumentException(r.getName() + " has active reservations. Cancel them first.");
            }
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete " + node.getName() + " and everything inside it?",
                "Delete", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            for (Resource r : node.getResources()) {
                data.getWaitlist().removeEntriesOf(r);
            }
            node.getParent().remove(node);
        }
    }

    // a resource is an object of one class, so a new type means a new object made by the factory
    private void changeType() {
        Resource old = selectedResource();
        if (data.hasReservations(old)) {
            throw new IllegalArgumentException(old.getName() + " has reservations, so its type cannot be changed.");
        }
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Study Room", "Laboratory", "Meeting Room", "Equipment"});
        typeBox.setSelectedItem(old.getType());
        boolean ok = askOkCancel(form(new String[]{"New type (its default rules apply)"},
                new JComponent[]{typeBox}), "Change type of " + old.getName());
        if (!ok) return;

        ResourceFactory factory = ResourceFactory.forType((String) typeBox.getSelectedItem());
        Resource fresh = factory.create(old.getName(), old.getCapacity(), old.getOwner(),
                old.isAccessible(), old.getFeaturesText());
        for (TimeSlot m : old.getMaintenance()) {
            fresh.addMaintenance(m);
        }
        data.getWaitlist().removeEntriesOf(old);
        old.getParent().replace(old, fresh);
    }

    private void addResource() {
        CampusNode parent = selectedLocation();
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Study Room", "Laboratory", "Meeting Room", "Equipment"});
        JTextField nameField = new JTextField();
        JSpinner capacityBox = new JSpinner(new SpinnerNumberModel(4, 1, 500, 1));
        JTextField ownerField = new JTextField();
        JCheckBox accessibleBox = new JCheckBox();
        JTextField featuresField = new JTextField();

        boolean ok = askOkCancel(form(
                new String[]{"Type", "Name", "Capacity", "Owner", "Accessible", "Features (comma separated)"},
                new JComponent[]{typeBox, nameField, capacityBox, ownerField, accessibleBox, featuresField}),
                "Add to " + parent.getName());
        if (!ok) return;

        String name = nameField.getText().trim();
        if (name.isEmpty() || data.findResource(name) != null) {
            throw new IllegalArgumentException("Please enter a name that is not used yet.");
        }
        // the factory decides which class is created
        ResourceFactory factory = ResourceFactory.forType((String) typeBox.getSelectedItem());
        parent.add(factory.create(name, (Integer) capacityBox.getValue(), ownerField.getText().trim(),
                accessibleBox.isSelected(), featuresField.getText()));
    }

    private void editResource() {
        Resource r = selectedResource();
        JSpinner capacityBox = new JSpinner(new SpinnerNumberModel(r.getCapacity(), 1, 500, 1));
        JTextField ownerField = new JTextField(r.getOwner());
        JCheckBox accessibleBox = new JCheckBox("", r.isAccessible());
        JTextField featuresField = new JTextField(r.getFeaturesText());
        JComboBox<Integer> openBox = hourBox(0, 23, r.getOpenHour());
        JComboBox<Integer> closeBox = hourBox(1, 24, r.getCloseHour());
        JComboBox<String> policyBox = new JComboBox<>(new String[]{"Immediate", "Admin approval", "Safety review + Admin"});
        policyBox.setSelectedItem(r.getApprovalPolicy().getName());

        boolean ok = askOkCancel(form(
                new String[]{"Capacity", "Owner", "Accessible", "Features", "Opens at", "Closes at", "Approval policy"},
                new JComponent[]{capacityBox, ownerField, accessibleBox, featuresField, openBox, closeBox, policyBox}),
                "Edit " + r.getName());
        if (!ok) return;

        int open = (Integer) openBox.getSelectedItem();
        int close = (Integer) closeBox.getSelectedItem();
        if (close <= open) {
            throw new IllegalArgumentException("Closing time must be after opening time.");
        }
        r.setCapacity((Integer) capacityBox.getValue());
        r.setOwner(ownerField.getText().trim());
        r.setAccessible(accessibleBox.isSelected());
        r.setFeatures(featuresField.getText());
        r.setHours(open, close);

        // swapping the strategy
        String policy = (String) policyBox.getSelectedItem();
        if (policy.equals("Immediate")) {
            r.setApprovalPolicy(new AutoApproval());
        } else if (policy.equals("Admin approval")) {
            r.setApprovalPolicy(new AdminApproval());
        } else {
            r.setApprovalPolicy(new SafetyReviewApproval());
        }
    }

    private void removeMaintenance() {
        Resource r = selectedResource();
        if (r.getMaintenance().isEmpty()) {
            throw new IllegalArgumentException(r.getName() + " has no maintenance periods.");
        }
        Object[] periods = r.getMaintenance().toArray();
        Object chosen = JOptionPane.showInputDialog(this, "Remove which period?", "Maintenance of " + r.getName(),
                JOptionPane.PLAIN_MESSAGE, null, periods, periods[0]);
        if (chosen != null) {
            r.removeMaintenance((TimeSlot) chosen);
        }
    }

    private void addMaintenance() {
        Resource r = selectedResource();
        JTextField dateField = new JTextField(tomorrow());
        JComboBox<Integer> fromBox = hourBox(0, 23, r.getOpenHour());
        JComboBox<Integer> toBox = hourBox(1, 24, r.getCloseHour());

        boolean ok = askOkCancel(form(new String[]{"Date", "From hour", "To hour"},
                new JComponent[]{dateField, fromBox, toBox}), "Maintenance of " + r.getName());
        if (ok) {
            TimeSlot slot = readSlot(dateField, fromBox, toBox);
            if (!slot.getEnd().isAfter(slot.getStart())) {
                throw new IllegalArgumentException("End time must be after start time.");
            }
            r.addMaintenance(slot);
        }
    }
}
