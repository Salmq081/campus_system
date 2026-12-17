package org.example;

import java.util.ArrayList;
import java.util.List;

// OBSERVER PATTERN (observer side)

// Observer 1: tells the owner of a reservation what happened to it
class NotificationObserver implements ReservationObserver {
    @Override
    public void update(Reservation r, String event) {
        String what = r.getResource().getName() + " on " + r.getSlot();
        String message = null;

        if (event.equals("SUBMITTED")) {
            message = "Request #" + r.getId() + " (" + what + ") is waiting for: " + r.getNextCheck() + ".";
        } else if (event.equals("CHECK_PASSED")) {
            message = "Request #" + r.getId() + " (" + what + ") passed a check. Next: " + r.getNextCheck() + ".";
        } else if (event.equals("CONFIRMED")) {
            message = "Reservation #" + r.getId() + " (" + what + ") is confirmed.";
        } else if (event.equals("REJECTED")) {
            message = "Request #" + r.getId() + " (" + what + ") was rejected.";
        } else if (event.equals("CANCELLED")) {
            message = "Reservation #" + r.getId() + " (" + what + ") was cancelled.";
        } else if (event.equals("MODIFIED")) {
            message = "Reservation #" + r.getId() + " was moved to " + what + ".";
        } else if (event.equals("NO_SHOW")) {
            message = "Reservation #" + r.getId() + " (" + what + ") was released because you did not check in.";
        } else if (event.equals("CHECKED_IN")) {
            message = "You checked in to " + what + ".";
        }

        if (message != null) {
            Notifications.send(r.getUser(), message);
        }
    }
}

class WaitlistEntry {
    private User user;
    private Resource resource;
    private TimeSlot slot;

    public WaitlistEntry(User user, Resource resource, TimeSlot slot) {
        this.user = user;
        this.resource = resource;
        this.slot = slot;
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
}

// Observer 2: when a slot reopens, the first eligible person in the queue (in the order in which
// they joined) is notified. Later people wait for the next opening.
class WaitlistManager implements ReservationObserver {
    private List<WaitlistEntry> entries = new ArrayList<>();
    private ReservationManager manager;
    private EligibilityProxy proxy;

    public WaitlistManager(ReservationManager manager, EligibilityProxy proxy) {
        this.manager = manager;
        this.proxy = proxy;
    }

    public void join(User user, Resource resource, TimeSlot slot) {
        entries.add(new WaitlistEntry(user, resource, slot));
    }

    public void leave(WaitlistEntry entry) {
        entries.remove(entry);
    }

    // used when a resource is deleted or replaced
    public void removeEntriesOf(Resource resource) {
        for (WaitlistEntry e : new ArrayList<>(entries)) {
            if (e.getResource() == resource) entries.remove(e);
        }
    }

    public List<WaitlistEntry> getEntriesOf(User user) {
        List<WaitlistEntry> mine = new ArrayList<>();
        for (WaitlistEntry e : entries) {
            if (e.getUser() == user) mine.add(e);
        }
        return mine;
    }

    @Override
    public void update(Reservation r, String event) {
        boolean slotReopened = event.equals("CANCELLED") || event.equals("REJECTED")
                || event.equals("NO_SHOW") || event.equals("MODIFIED");
        if (!slotReopened) return;

        for (WaitlistEntry e : new ArrayList<>(entries)) {
            if (e.getResource() != r.getResource()) continue;
            if (manager.findSlotProblem(e.getResource(), e.getSlot(), null) != null) continue; // still not free
            if (proxy.checkEligibility(e.getUser(), e.getResource(), e.getSlot()) != null) continue; // not eligible

            Notifications.send(e.getUser(), "Good news! " + e.getResource().getName() + " on "
                    + e.getSlot() + " is free now. You are next in the waitlist.");
            entries.remove(e);
            break; // notify only the next eligible person
        }
    }
}
