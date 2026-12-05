package org.example;

import java.time.LocalDate;

// Creates demo users, buildings, rooms, equipment and a few reservations
class SampleData {

    public static void load() {
        CampusData data = CampusData.getInstance();

        // ----- users -----
        User admin = new User("admin", "1234", "Dr. Admin", Role.ADMIN);
        User sara = new User("sara", "1234", "Sara Student", Role.STUDENT);
        User omar = new User("omar", "1234", "Omar Student", Role.STUDENT);
        User hana = new User("hana", "1234", "Dr. Hana Faculty", Role.FACULTY);
        User mona = new User("mona", "1234", "Mona Staff", Role.STAFF);

        sara.addTraining("Lab Safety");     // Omar has no training
        sara.addTraining("Equipment Training");
        hana.addTraining("Lab Safety");
        hana.addTraining("Equipment Training");
        hana.setEmailOn(true);              // Hana also gets emails

        data.addUser(admin);
        data.addUser(sara);
        data.addUser(omar);
        data.addUser(hana);
        data.addUser(mona);

        // ----- catalog (composite tree) -----
        Location engineering = new Location("Engineering Building");
        Location floor1 = new Location("Floor 1");
        Location floor2 = new Location("Floor 2");
        Location library = new Location("Library");
        data.getRoot().add(engineering);
        data.getRoot().add(library);
        engineering.add(floor1);
        engineering.add(floor2);

        ResourceFactory studyFactory = new StudyRoomFactory();
        ResourceFactory labFactory = new LaboratoryFactory();
        ResourceFactory meetingFactory = new MeetingRoomFactory();
        ResourceFactory equipmentFactory = new EquipmentFactory();

        floor1.add(studyFactory.create("Study Room E101", 6, "Engineering Dept", true, "Whiteboard"));
        floor1.add(labFactory.create("Electronics Lab", 20, "Dr. Hana", false, "Oscilloscopes, Soldering stations"));
        floor1.add(equipmentFactory.create("3D Printer", 1, "Engineering Dept", true, "3D Printer, PLA filament"));
        floor2.add(meetingFactory.create("Meeting Room M201", 12, "Dean's Office", true, "Projector, Video conferencing"));
        floor2.add(equipmentFactory.create("Oscilloscope Kit", 1, "Engineering Dept", false, "Oscilloscope"));
        library.add(studyFactory.create("Study Room S1", 4, "Library", true, "Whiteboard"));
        library.add(studyFactory.create("Study Room S2", 8, "Library", true, "Whiteboard, Projector"));

        // maintenance period for the 3D printer
        data.findResource("3D Printer").addMaintenance(TimeSlot.of(LocalDate.now().plusDays(4), 9, 17));

        // ----- reservations -----
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        LocalDate in2days = LocalDate.now().plusDays(2);
        ReservationService service = data.getService();

        service.book(sara, data.findResource("Study Room S1"), TimeSlot.of(tomorrow, 10, 12), "Group project");
        data.getWaitlist().join(omar, data.findResource("Study Room S1"), TimeSlot.of(tomorrow, 10, 12));

        service.book(hana, data.findResource("Electronics Lab"), TimeSlot.of(in2days, 13, 15), "Lab demo");   // pending
        service.book(mona, data.findResource("Meeting Room M201"), TimeSlot.of(tomorrow, 9, 11), "Staff meeting"); // pending

        // some cancellations, so the report has something to show
        Reservation c1 = service.book(omar, data.findResource("Study Room S2"), TimeSlot.of(in2days, 9, 10), "Study");
        data.getManager().cancel(c1);
        Reservation c2 = service.book(omar, data.findResource("Study Room S2"), TimeSlot.of(in2days, 10, 11), "Study");
        data.getManager().cancel(c2);
        service.book(omar, data.findResource("Study Room S2"), TimeSlot.of(in2days, 14, 16), "Revision");

        // clear the inbox noise created by the sample bookings, then leave one useful message
        for (User u : new User[]{admin, sara, omar, hana, mona}) {
            u.getNotifications().clear();
        }
        Notifications.send(sara, "Welcome to the Campus Reservation System!");
    }
}
