package org.example;

import java.util.ArrayList;
import java.util.List;

// STATE PATTERN
// A reservation behaves differently depending on its state.
// Actions that are not allowed in a state throw an exception.
abstract class ReservationState {
    abstract String getName();

    // does this state block the time slot for other users?
    boolean isActive() {
        return false;
    }

    boolean canModify() {
        return false;
    }

    void approve(Reservation r) {
        notAllowed("approved");
    }

    void reject(Reservation r) {
        notAllowed("rejected");
    }

    void cancel(Reservation r) {
        notAllowed("cancelled");
    }

    void checkIn(Reservation r) {
        notAllowed("checked in");
    }

    void markNoShow(Reservation r) {
        notAllowed("marked as no-show");
    }

    private void notAllowed(String action) {
        throw new BookingException("A reservation that is " + getName() + " cannot be " + action + ".");
    }
}

class PendingState extends ReservationState {
    String getName() {
        return "Pending";
    }

    boolean isActive() {
        return true;
    }

    boolean canModify() {
        return true;
    }

    void approve(Reservation r) {
        r.removeFirstCheck();
        if (r.getRemainingChecks().isEmpty()) {
            r.setState(new ConfirmedState());
        }
    }

    void reject(Reservation r) {
        r.setState(new RejectedState());
    }

    void cancel(Reservation r) {
        r.setState(new CancelledState());
    }
}

class ConfirmedState extends ReservationState {
    String getName() {
        return "Confirmed";
    }

    boolean isActive() {
        return true;
    }

    boolean canModify() {
        return true;
    }

    void cancel(Reservation r) {
        r.setState(new CancelledState());
    }

    void checkIn(Reservation r) {
        r.setState(new CheckedInState());
    }

    void markNoShow(Reservation r) {
        r.setState(new NoShowState());
    }
}

class CheckedInState extends ReservationState {
    String getName() {
        return "Checked-in";
    }

    boolean isActive() {
        return true;
    }
}

class CancelledState extends ReservationState {
    String getName() {
        return "Cancelled";
    }
}

class RejectedState extends ReservationState {
    String getName() {
        return "Rejected";
    }
}

class NoShowState extends ReservationState {
    String getName() {
        return "No-show";
    }
}

// The context class
class Reservation {
    private int id;
    private User user;
    private Resource resource;
    private TimeSlot slot;
    private String purpose;
    private ReservationState state = new PendingState();
    private List<String> remainingChecks;

    public Reservation(int id, User user, Resource resource, TimeSlot slot, String purpose) {
        this.id = id;
        this.user = user;
        this.resource = resource;
        this.slot = slot;
        this.purpose = purpose;
        // the approval strategy of the resource decides the checks
        this.remainingChecks = new ArrayList<>(resource.getApprovalPolicy().getRequiredChecks());
    }

    // the actions are forwarded to the current state
    public void approve() {
        state.approve(this);
    }

    public void reject() {
        state.reject(this);
    }

    public void cancel() {
        state.cancel(this);
    }

    public void checkIn() {
        state.checkIn(this);
    }

    public void markNoShow() {
        state.markNoShow(this);
    }

    public boolean isActive() {
        return state.isActive();
    }

    public boolean canModify() {
        return state.canModify();
    }

    public String getStatus() {
        return state.getName();
    }

    public void setState(ReservationState state) {
        this.state = state;
    }

    public List<String> getRemainingChecks() {
        return remainingChecks;
    }

    public void removeFirstCheck() {
        if (!remainingChecks.isEmpty()) {
            remainingChecks.remove(0);
        }
    }

    public String getNextCheck() {
        return remainingChecks.isEmpty() ? "-" : remainingChecks.get(0);
    }

    public int getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Resource getResource() {
        return resource;
    }

    public TimeSlot getSlot() {
        return slot;
    }

    public void setSlot(TimeSlot slot) {
        this.slot = slot;
    }

    public String getPurpose() {
        return purpose;
    }

    @Override
    public String toString() {
        return "#" + id + " " + resource.getName() + " [" + slot + "] " + getStatus();
    }
}
