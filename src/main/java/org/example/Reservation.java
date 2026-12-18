package org.example;

import java.util.ArrayList;
import java.util.List;

// STATE PATTERN
// A reservation behaves differently depending on its state.
// Actions that are not allowed in a state throw an exception.
abstract class ReservationState {
    public abstract String getName();

    // does this state block the time slot for other users?
    public boolean isActive() {
        return false;
    }

    public boolean canModify() {
        return false;
    }

    public void approve(Reservation r) {
        notAllowed("approved");
    }

    public void reject(Reservation r) {
        notAllowed("rejected");
    }

    public void cancel(Reservation r) {
        notAllowed("cancelled");
    }

    public void checkIn(Reservation r) {
        notAllowed("checked in");
    }

    public void markNoShow(Reservation r) {
        notAllowed("marked as no-show");
    }

    private void notAllowed(String action) {
        throw new BookingException("A reservation that is " + getName() + " cannot be " + action + ".");
    }
}

class PendingState extends ReservationState {
    public String getName() {
        return "Pending";
    }

    public boolean isActive() {
        return true;
    }

    public boolean canModify() {
        return true;
    }

    public void approve(Reservation r) {
        r.removeFirstCheck();
        if (r.getRemainingChecks().isEmpty()) {
            r.setState(new ConfirmedState());
        }
    }

    public void reject(Reservation r) {
        r.setState(new RejectedState());
    }

    public void cancel(Reservation r) {
        r.setState(new CancelledState());
    }
}

class ConfirmedState extends ReservationState {
    public String getName() {
        return "Confirmed";
    }

    public boolean isActive() {
        return true;
    }

    public boolean canModify() {
        return true;
    }

    public void cancel(Reservation r) {
        r.setState(new CancelledState());
    }

    public void checkIn(Reservation r) {
        r.setState(new CheckedInState());
    }

    public void markNoShow(Reservation r) {
        r.setState(new NoShowState());
    }
}

class CheckedInState extends ReservationState {
    public String getName() {
        return "Checked-in";
    }

    public boolean isActive() {
        return true;
    }
}

class CancelledState extends ReservationState {
    public String getName() {
        return "Cancelled";
    }
}

class RejectedState extends ReservationState {
    public String getName() {
        return "Rejected";
    }
}

class NoShowState extends ReservationState {
    public String getName() {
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
    private ReservationState state;
    private List<String> remainingChecks;

    public Reservation(int id, User user, Resource resource, TimeSlot slot, String purpose) {
        this(id, user, resource, slot, purpose,
                new ArrayList<>(resource.getApprovalPolicy().getRequiredChecks()), null);
    }

    Reservation(int id, User user, Resource resource, TimeSlot slot, String purpose,
                List<String> requiredChecks, ReservationState initialState) {
        this.id = id;
        this.user = user;
        this.resource = resource;
        this.slot = slot;
        this.purpose = purpose;
        this.remainingChecks = new ArrayList<>(requiredChecks);
        if (initialState != null) {
            this.state = initialState;
        } else {
            this.state = this.remainingChecks.isEmpty() ? new ConfirmedState() : new PendingState();
        }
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
