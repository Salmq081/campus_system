package org.example;

// PROXY PATTERN (protection proxy)
// The GUI talks to this proxy. It checks the eligibility of the user
// (role, time limit, training) and only then calls the real service.
class EligibilityProxy implements ReservationService {
    private ReservationManager manager;

    public EligibilityProxy(ReservationManager manager) {
        this.manager = manager;
    }

    // returns null if the user is eligible, otherwise the reason
    public String checkEligibility(User user, Resource resource, TimeSlot slot) {
        if (!slot.getEnd().isAfter(slot.getStart())) {
            return "End time must be after start time.";
        }
        if (!resource.canBeUsedBy(user.getRole())) {
            return user.getRole() + " accounts cannot reserve " + resource.getName() + ".";
        }
        if (slot.getHours() > user.getRole().getMaxHours()) {
            return user.getRole() + " accounts can reserve at most "
                    + user.getRole().getMaxHours() + " hours at a time.";
        }
        String training = resource.getRequiredTraining();
        if (training != null && !user.hasTraining(training)) {
            return resource.getName() + " requires the training: " + training + ".";
        }
        return null;
    }

    @Override
    public Reservation book(User user, Resource resource, TimeSlot slot, String purpose) {
        String problem = checkEligibility(user, resource, slot);
        if (problem != null) {
            throw new BookingException(problem);
        }
        return manager.book(user, resource, slot, purpose);
    }

    @Override
    public void modify(Reservation reservation, TimeSlot newSlot) {
        String problem = checkEligibility(reservation.getUser(), reservation.getResource(), newSlot);
        if (problem != null) {
            throw new BookingException(problem);
        }
        manager.modify(reservation, newSlot);
    }
}
