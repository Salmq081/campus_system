package org.example;

import java.time.LocalDate;

// Runnable scenarios, one for each design pattern (no GUI needed).
// Run this class to see every pattern working in the console.
public class PatternDemo {

    public static void main(String[] args) {
        SampleData.load();
        CampusData data = CampusData.getInstance();
        ReservationManager manager = data.getManager();
        ReservationService service = data.getService();

        User admin = data.login("admin", "1234");
        User sara = data.login("sara", "1234");
        User omar = data.login("omar", "1234");
        User hana = data.login("hana", "1234");
        User mona = data.login("mona", "1234");

        LocalDate day = LocalDate.now().plusDays(10); // a free day, away from the sample bookings

        // ---------------------------------------------------------------
        title("1. SINGLETON - one shared CampusData");
        CampusData a = CampusData.getInstance();
        CampusData b = CampusData.getInstance();
        System.out.println("Same object? " + (a == b));

        // ---------------------------------------------------------------
        title("2. FACTORY METHOD - creating resources without knowing the class");
        String[] types = {"Study Room", "Laboratory", "Meeting Room", "Equipment"};
        for (String type : types) {
            Resource r = ResourceFactory.forType(type).create("Demo " + type, 5, "Demo", true, "Demo feature");
            System.out.println(type + " -> " + r.getClass().getSimpleName()
                    + ", opens " + r.getOpenHour() + "-" + r.getCloseHour()
                    + ", policy: " + r.getApprovalPolicy().getName());
        }

        // ---------------------------------------------------------------
        title("3. BUILDER - building a reservation step by step");
        Reservation built = new ReservationBuilder()
                .setId(999)
                .setUser(sara)
                .setResource(data.findResource("Study Room E101"))
                .setSlot(TimeSlot.of(day, 9, 10))
                .setPurpose("Built by hand")
                .build();
        System.out.println(built + " for " + built.getUser().getName());
        try {
            new ReservationBuilder().setUser(sara).build();
        } catch (BookingException e) {
            System.out.println("Incomplete reservation rejected: " + e.getMessage());
        }

        // ---------------------------------------------------------------
        title("4. COMPOSITE - the campus tree");
        printTree(data.getRoot(), 0);
        System.out.println("Total bookable resources: " + data.getAllResources().size());

        // ---------------------------------------------------------------
        title("5. STRATEGY - each resource has its own approval policy");
        for (Resource r : data.getAllResources()) {
            System.out.println(r.getName() + " -> " + r.getApprovalPolicy().getName()
                    + " " + r.getApprovalPolicy().getRequiredChecks());
        }
        Resource printer = data.findResource("3D Printer");
        printer.setApprovalPolicy(new AdminApproval());
        System.out.println("Policy of 3D Printer changed at runtime -> " + printer.getApprovalPolicy().getName());
        printer.setApprovalPolicy(new AutoApproval());

        // ---------------------------------------------------------------
        title("6. PROXY - eligibility is checked before booking");
        Resource lab = data.findResource("Electronics Lab");
        tryBook(service, omar, lab, TimeSlot.of(day, 10, 12), "Omar (no Lab Safety training) books the lab");
        tryBook(service, mona, lab, TimeSlot.of(day, 10, 12), "Mona (staff) books the lab");
        tryBook(service, sara, data.findResource("Study Room E101"), TimeSlot.of(day, 9, 14), "Sara (student) books 5 hours");
        tryBook(service, sara, data.findResource("Meeting Room M201"), TimeSlot.of(day, 9, 10), "Sara (student) books a meeting room");
        tryBook(service, sara, data.findResource("Study Room E101"), TimeSlot.of(day, 9, 11), "Sara books Study Room E101, 2 hours");

        // ---------------------------------------------------------------
        title("7. STATE - the life of a lab reservation");
        Reservation labBooking = service.book(hana, lab, TimeSlot.of(day, 13, 15), "Lab session");
        System.out.println("After booking:      " + labBooking + "  next check: " + labBooking.getNextCheck());
        manager.approve(labBooking);
        System.out.println("After safety check: " + labBooking + "  next check: " + labBooking.getNextCheck());
        manager.approve(labBooking);
        System.out.println("After admin check:  " + labBooking);
        manager.checkIn(labBooking);
        System.out.println("After check-in:     " + labBooking);
        try {
            manager.cancel(labBooking);
        } catch (BookingException e) {
            System.out.println("Cancel after check-in blocked: " + e.getMessage());
        }

        // ---------------------------------------------------------------
        title("8. OBSERVER - cancelling a booking notifies the next eligible person on the waitlist");
        Resource room = data.findResource("Study Room S1");
        TimeSlot slot = TimeSlot.of(day, 16, 18);
        Reservation saraRoom = service.book(sara, room, slot, "Revision");
        System.out.println("Omar tries the same slot: " + manager.findSlotProblem(room, slot, null));
        data.getWaitlist().join(omar, room, slot);
        data.getWaitlist().join(hana, room, slot);
        System.out.println("Omar and Hana joined the waitlist. Sara cancels...");
        int omarBefore = omar.getNotifications().size();
        int hanaBefore = hana.getNotifications().size();
        manager.cancel(saraRoom);
        if (omar.getNotifications().size() > omarBefore) {
            System.out.println("Omar was notified first: " + omar.getNotifications().get(0));
        }
        if (hana.getNotifications().size() > hanaBefore) {
            System.out.println("Hana was notified: " + hana.getNotifications().get(0));
        } else {
            System.out.println("Hana was not notified because Omar was first in the queue.");
        }

        // ---------------------------------------------------------------
        title("9. DECORATOR - email / SMS wrapped around the in-app notification");
        sara.setEmailOn(false);
        sara.setSmsOn(false);
        System.out.println("-- Sara: in-app only");
        Notifications.send(sara, "Test message");
        sara.setEmailOn(true);
        sara.setSmsOn(true);
        System.out.println("-- Sara: in-app + email + SMS");
        Notifications.send(sara, "Test message");
        System.out.println("Inbox entry: " + sara.getNotifications().get(0));

        // ---------------------------------------------------------------
        title("EXTRA - editing the catalog");
        Resource printer2 = data.findResource("3D Printer");
        System.out.println("Maintenance periods of 3D Printer: " + printer2.getMaintenance().size());
        printer2.removeMaintenance(printer2.getMaintenance().get(0));
        System.out.println("After removing one: " + printer2.getMaintenance().size());
        Location library = (Location) data.getRoot().getChildren().get(1);
        Resource temp = ResourceFactory.forType("Study Room").create("Temp Room", 2, "Demo", true, "");
        library.add(temp);
        System.out.println("Added a temporary room: " + library.getChildren());
        temp.setName("Temp Room (renamed)");
        System.out.println("Renamed: " + library.getChildren());
        Resource asMeeting = ResourceFactory.forType("Meeting Room").create(temp.getName(), 2, "Demo", true, "");
        library.replace(temp, asMeeting);
        System.out.println("Changed its type: " + data.findResource("Temp Room (renamed)").getType());
        library.remove(asMeeting);
        System.out.println("Deleted it: " + library.getChildren());

        // ---------------------------------------------------------------
        title("EXTRA - conflicts, reports and calendar");
        System.out.println("Double booking: " + manager.findSlotProblem(data.findResource("Study Room S1"),
                TimeSlot.of(LocalDate.now().plusDays(1), 11, 12), null));
        System.out.println(Reports.frequentCancellations(2));
        System.out.println(CalendarSync.export(data.getReservationsOf(hana)));

        // ---------------------------------------------------------------
        title("EXTRA - unused reservations are released automatically (and notify waitlist)");
        LocalDate later = LocalDate.now().plusDays(11);
        Reservation unused = service.book(sara, data.findResource("Study Room E101"), TimeSlot.of(later, 9, 11), "Will not come");
        data.getWaitlist().join(omar, data.findResource("Study Room E101"), TimeSlot.of(later, 9, 11));
        Reservation used = service.book(hana, data.findResource("Study Room E101"), TimeSlot.of(later, 11, 12), "Will come");
        manager.checkIn(used);
        System.out.println("Before: " + unused + "   " + used);
        manager.releaseUnused(later.atTime(9, 10));
        System.out.println("At 09:10 (inside the 15-min grace window): " + unused);
        int omarCount = omar.getNotifications().size();
        manager.releaseUnused(later.atTime(9, 20));
        System.out.println("At 09:20 (past 15-min grace window): " + unused + "   " + used);
        if (omar.getNotifications().size() > omarCount) {
            System.out.println("Waitlist notified after no-show: " + omar.getNotifications().get(0));
        }
    }

    static void title(String text) {
        System.out.println("\n===== " + text + " =====");
    }

    static void printTree(CampusNode node, int level) {
        String indent = "";
        for (int i = 0; i < level; i++) {
            indent += "  ";
        }
        System.out.println(indent + "- " + node.getName());
        for (CampusNode child : node.getChildren()) {
            printTree(child, level + 1);
        }
    }

    static void tryBook(ReservationService service, User user, Resource resource, TimeSlot slot, String what) {
        try {
            Reservation r = service.book(user, resource, slot, "demo");
            System.out.println(what + " -> OK: " + r);
        } catch (BookingException e) {
            System.out.println(what + " -> BLOCKED: " + e.getMessage());
        }
    }
}
