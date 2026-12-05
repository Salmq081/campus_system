package org.example;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

// Mock calendar import / export
class CalendarSync {

    // Export reservations in a simple iCalendar-like text format
    public static String export(List<Reservation> reservations) {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
        String text = "BEGIN:VCALENDAR\n";
        for (Reservation r : reservations) {
            if (!r.isActive()) continue;
            text += "BEGIN:VEVENT\n";
            text += "SUMMARY:" + r.getPurpose() + " @ " + r.getResource().getName() + "\n";
            text += "DTSTART:" + r.getSlot().getStart().format(format) + "\n";
            text += "DTEND:" + r.getSlot().getEnd().format(format) + "\n";
            text += "STATUS:" + r.getStatus() + "\n";
            text += "END:VEVENT\n";
        }
        text += "END:VCALENDAR\n";
        return text;
    }

    // Import events written one per line:  resourceName,yyyy-MM-dd,startHour,endHour,title
    // Each line becomes a booking for the user. Returns a report of what happened.
    public static String importEvents(User user, String text) {
        String report = "";
        for (String line : text.split("\n")) {
            if (line.trim().isEmpty()) continue;
            try {
                String[] parts = line.split(",");
                Resource resource = CampusData.getInstance().findResource(parts[0].trim());
                if (resource == null) {
                    throw new BookingException("Unknown resource " + parts[0].trim());
                }
                LocalDate date = LocalDate.parse(parts[1].trim());
                int start = Integer.parseInt(parts[2].trim());
                int end = Integer.parseInt(parts[3].trim());
                String title = parts[4].trim();

                CampusData.getInstance().getService().book(user, resource, TimeSlot.of(date, start, end), title);
                report += "OK:      " + line + "\n";
            } catch (Exception e) {
                report += "FAILED:  " + line + "  (" + e.getMessage() + ")\n";
            }
        }
        return report;
    }
}
