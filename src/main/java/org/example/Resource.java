package org.example;

import java.util.ArrayList;
import java.util.List;

// COMPOSITE PATTERN
// Campus > Building > Floor > Room / Equipment
// A Location (composite) contains other Locations and Resources (leaves).
// Both have the same methods, so the GUI never needs to ask "which one is it?".
interface CampusNode {
    String getName();

    void setName(String name);

    Location getParent();

    void setParent(Location parent);

    boolean isLeaf();

    // children of a location (a leaf has none)
    List<CampusNode> getChildren();

    // only a location can contain other nodes
    void add(CampusNode child);

    // all bookable resources under this node
    List<Resource> getResources();

    // text shown in the catalog screen
    String getDetails();
}

class Location implements CampusNode {
    private String name;
    private Location parent;
    private List<CampusNode> children = new ArrayList<>();

    public Location(String name) {
        this.name = name;
    }

    @Override
    public void add(CampusNode child) {
        children.add(child);
        child.setParent(this);
    }

    public void remove(CampusNode child) {
        children.remove(child);
        child.setParent(null);
    }

    // puts newChild in the place of oldChild
    public void replace(CampusNode oldChild, CampusNode newChild) {
        children.set(children.indexOf(oldChild), newChild);
        newChild.setParent(this);
        oldChild.setParent(null);
    }

    @Override
    public List<CampusNode> getChildren() {
        return children;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public Location getParent() {
        return parent;
    }

    @Override
    public void setParent(Location parent) {
        this.parent = parent;
    }

    @Override
    public boolean isLeaf() {
        return false;
    }

    public String getPath() {
        if (parent == null) return name;
        return parent.getPath() + " > " + name;
    }

    @Override
    public List<Resource> getResources() {
        List<Resource> all = new ArrayList<>();
        for (CampusNode child : children) {
            all.addAll(child.getResources());
        }
        return all;
    }

    @Override
    public String getDetails() {
        return getPath() + "\n\nContains " + getResources().size() + " bookable resource(s).";
    }

    @Override
    public String toString() {
        return name;
    }
}

// Leaf: something that can be reserved
abstract class Resource implements CampusNode {
    private String name;
    private int capacity;
    private String owner;
    private boolean accessible;
    private List<String> features = new ArrayList<>();
    private int openHour = 8;
    private int closeHour = 20;
    private int checkInWindowMinutes = 15;
    private List<TimeSlot> maintenance = new ArrayList<>();
    private String requiredTraining; // null = no training needed
    private List<Role> allowedRoles = new ArrayList<>();
    private ApprovalPolicy approvalPolicy = new AutoApproval();
    private Location parent;

    public Resource(String name, int capacity, String owner) {
        this.name = name;
        this.capacity = capacity;
        this.owner = owner;
        // everybody may use a resource unless a subclass says otherwise
        for (Role role : Role.values()) {
            allowedRoles.add(role);
        }
    }

    public abstract String getType();

    // ---------- getters / setters ----------
    @Override
    public String getName() {
        return name;
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public boolean isAccessible() {
        return accessible;
    }

    public void setAccessible(boolean accessible) {
        this.accessible = accessible;
    }

    public String getFeaturesText() {
        return String.join(", ", features);
    }

    // features are written as comma separated text: "Projector, Whiteboard"
    public void setFeatures(String text) {
        features.clear();
        for (String part : text.split(",")) {
            if (!part.trim().isEmpty()) {
                features.add(part.trim());
            }
        }
    }

    public boolean hasFeature(String text) {
        for (String f : features) {
            if (f.toLowerCase().contains(text.toLowerCase())) return true;
        }
        return false;
    }

    public int getOpenHour() {
        return openHour;
    }

    public int getCloseHour() {
        return closeHour;
    }

    public void setHours(int openHour, int closeHour) {
        this.openHour = openHour;
        this.closeHour = closeHour;
    }

    public int getCheckInWindowMinutes() {
        return checkInWindowMinutes;
    }

    public void setCheckInWindowMinutes(int checkInWindowMinutes) {
        this.checkInWindowMinutes = checkInWindowMinutes;
    }

    public String getRequiredTraining() {
        return requiredTraining;
    }

    public void setRequiredTraining(String requiredTraining) {
        this.requiredTraining = requiredTraining;
    }

    public void disallow(Role role) {
        allowedRoles.remove(role);
    }

    public List<Role> getAllowedRoles() {
        return allowedRoles;
    }

    public boolean canBeUsedBy(Role role) {
        return allowedRoles.contains(role);
    }

    public ApprovalPolicy getApprovalPolicy() {
        return approvalPolicy;
    }

    public void setApprovalPolicy(ApprovalPolicy approvalPolicy) {
        this.approvalPolicy = approvalPolicy;
    }

    // ---------- maintenance and opening hours ----------
    public void addMaintenance(TimeSlot slot) {
        for (TimeSlot m : maintenance) {
            if (m.getStart().equals(slot.getStart()) && m.getEnd().equals(slot.getEnd())) {
                return;
            }
        }
        maintenance.add(slot);
    }

    public void removeMaintenance(TimeSlot slot) {
        maintenance.remove(slot);
    }

    public List<TimeSlot> getMaintenance() {
        return maintenance;
    }

    public boolean isUnderMaintenance(TimeSlot slot) {
        for (TimeSlot m : maintenance) {
            if (m.overlaps(slot)) return true;
        }
        return false;
    }

    public boolean isOpen(TimeSlot slot) {
        TimeSlot day = TimeSlot.of(slot.getStart().toLocalDate(), openHour, closeHour);
        return !slot.getStart().isBefore(day.getStart()) && !slot.getEnd().isAfter(day.getEnd());
    }

    // ---------- composite ----------
    @Override
    public Location getParent() {
        return parent;
    }

    @Override
    public void setParent(Location parent) {
        this.parent = parent;
    }

    @Override
    public boolean isLeaf() {
        return true;
    }

    @Override
    public List<CampusNode> getChildren() {
        return new ArrayList<>(); // a leaf has no children
    }

    @Override
    public void add(CampusNode child) {
        throw new IllegalArgumentException("A room or equipment cannot contain other items.");
    }

    public String getLocationPath() {
        return parent == null ? "-" : parent.getPath();
    }

    @Override
    public List<Resource> getResources() {
        List<Resource> me = new ArrayList<>();
        me.add(this);
        return me;
    }

    @Override
    public String getDetails() {
        String text = name + "  (" + getType() + ")\n\n";
        text += "Location:   " + getLocationPath() + "\n";
        text += "Owner:      " + owner + "\n";
        text += "Capacity:   " + capacity + "\n";
        text += "Accessible: " + (accessible ? "Yes" : "No") + "\n";
        text += "Features:   " + getFeaturesText() + "\n";
        text += "Open hours: " + openHour + ":00 - " + closeHour + ":00\n";
        text += "Check-in:   within " + checkInWindowMinutes + " min of start\n";
        text += "Approval:   " + approvalPolicy.getName() + "\n";
        text += "Training:   " + (requiredTraining == null ? "none" : requiredTraining) + "\n";
        text += "Allowed:    " + allowedRoles + "\n\nMaintenance periods:\n";
        if (maintenance.isEmpty()) {
            text += "  none\n";
        }
        for (TimeSlot m : maintenance) {
            text += "  " + m + "\n";
        }
        return text;
    }

    @Override
    public String toString() {
        return name;
    }
}

// Each kind of resource has its own default rules
class StudyRoom extends Resource {
    public StudyRoom(String name, int capacity, String owner) {
        super(name, capacity, owner);
        setHours(8, 22);
        // everybody can use it, no training, booked immediately
    }

    @Override
    public String getType() {
        return "Study Room";
    }
}

class Laboratory extends Resource {
    public Laboratory(String name, int capacity, String owner) {
        super(name, capacity, owner);
        setHours(9, 17);
        setCheckInWindowMinutes(30);
        setRequiredTraining("Lab Safety");
        disallow(Role.STAFF);
        setApprovalPolicy(new SafetyReviewApproval());
    }

    @Override
    public String getType() {
        return "Laboratory";
    }
}

class MeetingRoom extends Resource {
    public MeetingRoom(String name, int capacity, String owner) {
        super(name, capacity, owner);
        setHours(8, 20);
        disallow(Role.STUDENT);
        setApprovalPolicy(new AdminApproval());
    }

    @Override
    public String getType() {
        return "Meeting Room";
    }
}

class Equipment extends Resource {
    public Equipment(String name, int capacity, String owner) {
        super(name, capacity, owner);
        setHours(9, 17);
        setCheckInWindowMinutes(30);
        setRequiredTraining("Equipment Training");
    }

    @Override
    public String getType() {
        return "Equipment";
    }
}
