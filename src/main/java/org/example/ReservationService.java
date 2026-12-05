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

    public void addObserver(ReservationObserver observer) {
        observers.add(observer);
    }

    private void fire(Reservation reservation, String event) {
        for (ReservationObserver observer : observers) {
            observer.update(reservation, event);
        }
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

        if (reservation.getRemainingChecks().isEmpty()) {
            reservation.approve(); // immediate booking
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
        reservation.checkIn();
        fire(reservation, "CHECKED_IN");
    }

    // the slot is released for other people
    public void markNoShow(Reservation reservation) {
        reservation.markNoShow();
        fire(reservation, "NO_SHOW");
    }

    // Confirmed reservations that were not checked in within 15 minutes after their start are released
    public void releaseUnused(LocalDateTime now) {
        for (Reservation r : new ArrayList<>(CampusData.getInstance().getReservations())) {
            if (r.getStatus().equals("Confirmed") && r.getSlot().getStart().plusMinutes(15).isBefore(now)) {
                markNoShow(r);
            }
        }
    }

    // returns null if the slot is fine, otherwise the reason it is not
    public String findSlotProblem(Resource resource, TimeSlot slot, Reservation ignore) {
        if (!slot.getEnd().isAfter(slot.getStart())) {
            return "End time must be after start time.";
        }
        if (slot.getStart().isBefore(LocalDateTime.now())) {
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

    public boolean hasConflict(Resource resource, TimeSlot slot, Reservation ignore) {
        for (Reservation r : CampusData.getInstance().getReservations()) {
            if (r == ignore || r.getResource() != resource || !r.isActive()) continue;
            if (r.getSlot().overlaps(slot)) return true;
        }
        return false;
    }
}
