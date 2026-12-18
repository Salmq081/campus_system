package org.example;

import java.util.ArrayList;
import java.util.List;

// BUILDER PATTERN
// A reservation has many parts. The builder sets them step by step,
// validates the inputs, extracts required policy checks, and chooses the initial lifecycle state.
class ReservationBuilder {
    private int id;
    private User user;
    private Resource resource;
    private TimeSlot slot;
    private String purpose = "";

    public ReservationBuilder setId(int id) {
        this.id = id;
        return this;
    }

    public ReservationBuilder setUser(User user) {
        this.user = user;
        return this;
    }

    public ReservationBuilder setResource(Resource resource) {
        this.resource = resource;
        return this;
    }

    public ReservationBuilder setSlot(TimeSlot slot) {
        this.slot = slot;
        return this;
    }

    public ReservationBuilder setPurpose(String purpose) {
        this.purpose = purpose;
        return this;
    }

    public Reservation build() {
        if (user == null || resource == null || slot == null) {
            throw new BookingException("A reservation needs a user, a resource and a time.");
        }
        if (!slot.getEnd().isAfter(slot.getStart())) {
            throw new BookingException("End time must be after start time.");
        }
        String cleanPurpose = (purpose == null || purpose.trim().isEmpty()) ? "General use" : purpose.trim();
        List<String> checks = new ArrayList<>(resource.getApprovalPolicy().getRequiredChecks());
        ReservationState initialState = checks.isEmpty() ? new ConfirmedState() : new PendingState();
        return new Reservation(id, user, resource, slot, cleanPurpose, checks, initialState);
    }
}
