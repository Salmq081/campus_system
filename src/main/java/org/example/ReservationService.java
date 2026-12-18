package org.example;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Thrown whenever a booking rule is broken. The GUI shows its message.
class BookingException extends RuntimeException {
    public BookingException(String message) {
        super(message);
    }
}

// The interface shared by the real service and the proxy
interface ReservationService {
    Reservation book(User user, Resource resource, TimeSlot slot, String purpose);

    void modify(Reservation reservation, TimeSlot newSlot);
}

// OBSERVER PATTERN (subject side)
// Every change of a reservation is announced to all observers.
interface ReservationObserver {
    void update(Reservation reservation, String event);
}

// The real service: checks the time rules and keeps reservations conflict free
class ReservationManager implements ReservationService {
    private List<ReservationObserver> observers = new ArrayList<>();
    private LocalDateTime evaluationTime;

    public void addObserver(ReservationObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(ReservationObserver observer) {
        observers.remove(observer);
    }

    private void fire(Reservation reservation, String event) {
        for (ReservationObserver observer : observers) {
            observer.update(reservation, event);
        }
    }

    LocalDateTime currentReferenceTime() {
        return evaluationTime != null ? evaluationTime : LocalDateTime.now();
    }

    @Override
    public Reservation book(User user, Resource resource, TimeSlot slot, String purpose) {
        String problem = findSlotProblem(resource, slot, null);
        if (problem != null) {
            throw new BookingException(problem);
        }

        CampusData data = CampusData.getInstance();
        Reservation reservation = new ReservationBuilder()
                .setId(data.nextId())
                .setUser(user)
                .setResource(resource)
                .setSlot(slot)
                .setPurpose(purpose)
                .build();
        data.addReservation(reservation);

        if (reservation.getStatus().equals("Confirmed")) {
            fire(reservation, "CONFIRMED");
        } else {
            fire(reservation, "SUBMITTED");
        }
        return reservation;
    }

    @Override
    public void modify(Reservation reservation, TimeSlot newSlot) {
        if (!reservation.canModify()) {
            throw new BookingException("A " + reservation.getStatus() + " reservation cannot be changed.");
        }
        if (reservation.getSlot().getStart().equals(newSlot.getStart())
                && reservation.getSlot().getEnd().equals(newSlot.getEnd())) {
            throw new BookingException("The reservation is already scheduled for that time.");
        }
        String problem = findSlotProblem(reservation.getResource(), newSlot, reservation);
        if (problem != null) {
            throw new BookingException(problem);
        }
        reservation.setSlot(newSlot);
        fire(reservation, "MODIFIED");
    }

    public void cancel(Reservation reservation) {
        reservation.cancel();
        fire(reservation, "CANCELLED");
    }

    // approves the next check; when the last check passes it becomes Confirmed
    public void approve(Reservation reservation) {
        reservation.approve();
        if (reservation.getStatus().equals("Confirmed")) {
            fire(reservation, "CONFIRMED");
        } else {
            fire(reservation, "CHECK_PASSED");
        }
    }

    public void reject(Reservation reservation) {
        reservation.reject();
        fire(reservation, "REJECTED");
    }

    public void checkIn(Reservation reservation) {
        if (reservation.getSlot().getEnd().isBefore(LocalDateTime.now())) {
            throw new BookingException("Cannot check in after the reservation has already ended.");
        }
        reservation.checkIn();
        fire(reservation, "CHECKED_IN");
    }

    // the slot is released for other people
    public void markNoShow(Reservation reservation) {
        reservation.markNoShow();
        fire(reservation, "NO_SHOW");
    }

    // Confirmed reservations that were not checked in within their resource's check-in window are released
    public void releaseUnused(LocalDateTime now) {
        releaseUnusedCount(now);
    }

    public int releaseUnusedCount(LocalDateTime now) {
        int released = 0;
        LocalDateTime previous = this.evaluationTime;
        this.evaluationTime = now;
        try {
            for (Reservation r : new ArrayList<>(CampusData.getInstance().getReservations())) {
                int graceMinutes = r.getResource().getCheckInWindowMinutes();
                if (r.getStatus().equals("Confirmed")
                        && r.getSlot().getStart().plusMinutes(graceMinutes).isBefore(now)) {
                    markNoShow(r);
                    released++;
                }
            }
        } finally {
            this.evaluationTime = previous;
        }
        return released;
    }

    // returns null if the slot is fine, otherwise the reason it is not
    public String findSlotProblem(Resource resource, TimeSlot slot, Reservation ignore) {
        if (!slot.getEnd().isAfter(slot.getStart())) {
            return "End time must be after start time.";
        }
        if (slot.getStart().isBefore(currentReferenceTime())) {
            return "This time is in the past.";
        }
        if (!resource.isOpen(slot)) {
            return "Closed (open " + resource.getOpenHour() + ":00-" + resource.getCloseHour() + ":00).";
        }
        if (resource.isUnderMaintenance(slot)) {
            return "Under maintenance.";
        }
        if (hasConflict(resource, slot, ignore)) {
            return "Already reserved.";
        }
        return null;
    }

    // used by the waitlist observer: allows slots already in progress (e.g. released after no-show) as long as they have not ended
    public boolean isSlotOpenForWaitlist(Resource resource, TimeSlot slot) {
        if (!slot.getEnd().isAfter(slot.getStart())) return false;
        if (!slot.getEnd().isAfter(currentReferenceTime())) return false;
        if (!resource.isOpen(slot)) return false;
        if (resource.isUnderMaintenance(slot)) return false;
        return !hasConflict(resource, slot, null);
    }

    public boolean hasConflict(Resource resource, TimeSlot slot, Reservation ignore) {
        for (Reservation r : CampusData.getInstance().getReservations()) {
            if (r == ignore || r.getResource() != resource || !r.isActive()) continue;
            if (r.getSlot().overlaps(slot)) return true;
        }
        return false;
    }
}
