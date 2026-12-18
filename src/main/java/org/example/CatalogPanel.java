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
    private CampusNode rememberedSelection;

    public CatalogPanel(User user) {
        super(user);
        setLayout(new BorderLayout(0, 12));

        details.setEditable(false);
        details.setBorder(UiStyle.padding(12, 14, 12, 14));
        details.setFont(UiStyle.font(java.awt.Font.PLAIN, 13f));
        tree.setBorder(UiStyle.padding(6, 6, 6, 6));
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, UiStyle.scroll(tree), UiStyle.scroll(details));
        split.setBorder(null);
        split.setDividerSize(8);
        split.setOpaque(false);
        split.setDividerLocation(320);
        add(split, BorderLayout.CENTER);

        tree.addTreeSelectionListener(e -> showDetails());

        // only administrators get the edit buttons
        if (user.getRole() == Role.ADMIN) {
            JButton addLocationButton = UiStyle.primary("Add building / floor");
            JButton renameButton = UiStyle.button("Rename selected");
            JButton deleteButton = UiStyle.danger("Delete selected");
            JButton addResourceButton = UiStyle.primary("Add room / equipment");
            JButton editButton = UiStyle.button("Edit resource");
            JButton typeButton = UiStyle.button("Change type");
            JButton maintenanceButton = UiStyle.button("Add maintenance period");
            JButton removeMaintenanceButton = UiStyle.button("Remove maintenance period");

            add(toolbar(addLocationButton, addResourceButton, renameButton, editButton, typeButton,
                    maintenanceButton, removeMaintenanceButton, deleteButton), BorderLayout.SOUTH);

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
        CampusNode toSelect = rememberedSelection;
        rememberedSelection = null;
        if (toSelect == null) {
            DefaultMutableTreeNode current = (DefaultMutableTreeNode) tree.getLastSelectedPathComponent();
            if (current != null) {
                toSelect = (CampusNode) current.getUserObject();
            }
        }

        DefaultMutableTreeNode rootNode = buildTree(data.getRoot());
        tree.setModel(new DefaultTreeModel(rootNode));
        for (int i = 0; i < tree.getRowCount(); i++) {
            tree.expandRow(i);
        }

        DefaultMutableTreeNode match = toSelect == null ? null : findTreeNode(rootNode, toSelect);
        if (match != null) {
            javax.swing.tree.TreePath path = new javax.swing.tree.TreePath(match.getPath());
            tree.setSelectionPath(path);
            showDetails();
        } else {
            details.setText("Select a building, floor, room or piece of equipment.");
        }
    }

    private DefaultMutableTreeNode findTreeNode(DefaultMutableTreeNode root, CampusNode target) {
        if (root.getUserObject() == target) return root;
        for (int i = 0; i < root.getChildCount(); i++) {
            DefaultMutableTreeNode found = findTreeNode((DefaultMutableTreeNode) root.getChildAt(i), target);
            if (found != null) return found;
        }
        return null;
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
            Location created = new Location(name.trim());
            parent.add(created);
            rememberedSelection = created;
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
        rememberedSelection = fresh;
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
        Resource created = factory.create(name, (Integer) capacityBox.getValue(), ownerField.getText().trim(),
                accessibleBox.isSelected(), featuresField.getText());
        parent.add(created);
        rememberedSelection = created;
    }

    private void editResource() {
        Resource r = selectedResource();
        JSpinner capacityBox = new JSpinner(new SpinnerNumberModel(r.getCapacity(), 1, 500, 1));
        JTextField ownerField = new JTextField(r.getOwner());
        JCheckBox accessibleBox = new JCheckBox("", r.isAccessible());
        JTextField featuresField = new JTextField(r.getFeaturesText());
        JComboBox<Integer> openBox = hourBox(0, 23, r.getOpenHour());
        JComboBox<Integer> closeBox = hourBox(1, 24, r.getCloseHour());
        JSpinner checkInBox = new JSpinner(new SpinnerNumberModel(r.getCheckInWindowMinutes(), 5, 180, 5));
        JComboBox<String> trainingBox = new JComboBox<>(new String[]{"None", "Lab Safety", "Equipment Training"});
        trainingBox.setEditable(true);
        trainingBox.setSelectedItem(r.getRequiredTraining() == null ? "None" : r.getRequiredTraining());
        JComboBox<String> policyBox = new JComboBox<>(new String[]{"Immediate", "Admin approval", "Safety review + Admin"});
        policyBox.setSelectedItem(r.getApprovalPolicy().getName());

        boolean ok = askOkCancel(form(
                new String[]{"Capacity", "Owner", "Accessible", "Features", "Opens at", "Closes at",
                        "Check-in window (min)", "Required training", "Approval policy"},
                new JComponent[]{capacityBox, ownerField, accessibleBox, featuresField, openBox, closeBox,
                        checkInBox, trainingBox, policyBox}),
                "Edit " + r.getName());
        if (!ok) return;

        int open = (Integer) openBox.getSelectedItem();
        int close = (Integer) closeBox.getSelectedItem();
        if (close <= open) {
            throw new IllegalArgumentException("Closing time must be after opening time.");
        }
        for (Reservation res : data.getReservations()) {
            if (res.getResource() == r && res.isActive()) {
                TimeSlot dayWindow = TimeSlot.of(res.getSlot().getStart().toLocalDate(), open, close);
                if (res.getSlot().getStart().isBefore(dayWindow.getStart())
                        || res.getSlot().getEnd().isAfter(dayWindow.getEnd())) {
                    throw new IllegalArgumentException("Active reservation #" + res.getId() + " (" + res.getSlot()
                            + ") falls outside " + open + ":00-" + close + ":00. Cancel or move it first.");
                }
            }
        }
        r.setCapacity((Integer) capacityBox.getValue());
        r.setOwner(ownerField.getText().trim());
        r.setAccessible(accessibleBox.isSelected());
        r.setFeatures(featuresField.getText());
        r.setHours(open, close);
        r.setCheckInWindowMinutes((Integer) checkInBox.getValue());

        Object trainingItem = trainingBox.getSelectedItem();
        String training = trainingItem == null ? "" : trainingItem.toString().trim();
        r.setRequiredTraining(training.isEmpty() || training.equalsIgnoreCase("None") ? null : training);

        // swapping the strategy
        String policy = (String) policyBox.getSelectedItem();
        if (policy.equals("Immediate")) {
            r.setApprovalPolicy(new AutoApproval());
        } else if (policy.equals("Admin approval")) {
            r.setApprovalPolicy(new AdminApproval());
        } else {
            r.setApprovalPolicy(new SafetyReviewApproval());
        }
        rememberedSelection = r;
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
            rememberedSelection = r;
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
            java.util.List<Reservation> conflicts = new java.util.ArrayList<>();
            for (Reservation res : data.getReservations()) {
                if (res.getResource() == r && res.isActive() && res.getSlot().overlaps(slot)) {
                    conflicts.add(res);
                }
            }
            if (!conflicts.isEmpty()) {
                int answer = JOptionPane.showConfirmDialog(this,
                        r.getName() + " has " + conflicts.size() + " active reservation(s) during this maintenance period.\n"
                                + "Cancel conflicting reservation(s) and notify affected user(s)?",
                        "Conflicting reservations", JOptionPane.YES_NO_OPTION);
                if (answer != JOptionPane.YES_OPTION) {
                    return;
                }
            }
            // add maintenance first so waitlist observers know the slot is under maintenance, not free
            r.addMaintenance(slot);
            for (Reservation res : conflicts) {
                data.getManager().cancel(res);
            }
            rememberedSelection = r;
        }
    }
}
