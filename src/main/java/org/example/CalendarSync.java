package org.example;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

// Mock calendar import / export (supports iCalendar .ics and line-based CSV events)
class CalendarSync {

    private static final DateTimeFormatter ICS_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");

    // Export reservations in RFC 5545 iCalendar (.ics) format
    public static String export(List<Reservation> reservations) {
        StringBuilder text = new StringBuilder();
        text.append("BEGIN:VCALENDAR\n");
        text.append("VERSION:2.0\n");
        text.append("PRODID:-//Campus Facilities Reservation System//EN\n");
        for (Reservation r : reservations) {
            if (!r.isActive()) continue;
            text.append("BEGIN:VEVENT\n");
            text.append("UID:reservation-").append(r.getId()).append("@campus.edu\n");
            text.append("SUMMARY:").append(r.getPurpose()).append(" @ ").append(r.getResource().getName()).append("\n");
            text.append("LOCATION:").append(r.getResource().getLocationPath()).append("\n");
            text.append("DTSTART:").append(r.getSlot().getStart().format(ICS_FORMAT)).append("\n");
            text.append("DTEND:").append(r.getSlot().getEnd().format(ICS_FORMAT)).append("\n");
            text.append("STATUS:").append(r.getStatus()).append("\n");
            text.append("END:VEVENT\n");
        }
        text.append("END:VCALENDAR\n");
        return text.toString();
    }

    // Import events from either CSV lines (resourceName,yyyy-MM-dd,startHour,endHour,title)
    // or iCalendar VEVENT blocks (BEGIN:VEVENT ... END:VEVENT). Returns a report of what happened.
    public static String importEvents(User user, String text) {
        if (text != null && text.contains("BEGIN:VEVENT")) {
            return importIcsEvents(user, text);
        }
        StringBuilder report = new StringBuilder();
        for (String rawLine : text.split("\r?\n")) {
            String line = rawLine.trim();
            if (line.isEmpty()) continue;
            try {
                String[] parts = line.split(",", 5);
                if (parts.length < 5) {
                    throw new BookingException("Expected format: resource,yyyy-MM-dd,startHour,endHour,title");
                }
                Resource resource = CampusData.getInstance().findResource(parts[0].trim());
                if (resource == null) {
                    throw new BookingException("Unknown resource " + parts[0].trim());
                }
                LocalDate date = LocalDate.parse(parts[1].trim());
                int start = Integer.parseInt(parts[2].trim());
                int end = Integer.parseInt(parts[3].trim());
                String title = parts[4].trim();

                CampusData.getInstance().getService().book(user, resource, TimeSlot.of(date, start, end), title);
                report.append("OK:      ").append(line).append("\n");
            } catch (Exception e) {
                report.append("FAILED:  ").append(line).append("  (").append(e.getMessage()).append(")\n");
            }
        }
        return report.toString();
    }

    private static String importIcsEvents(User user, String text) {
        StringBuilder report = new StringBuilder();
        String summary = null;
        String dtStart = null;
        String dtEnd = null;
        boolean inEvent = false;

        for (String rawLine : text.split("\r?\n")) {
            String line = rawLine.trim();
            if (line.equals("BEGIN:VEVENT")) {
                inEvent = true;
                summary = null;
                dtStart = null;
                dtEnd = null;
            } else if (line.equals("END:VEVENT") && inEvent) {
                inEvent = false;
                String label = summary != null ? summary : "VEVENT";
                try {
                    if (summary == null || dtStart == null || dtEnd == null) {
                        throw new BookingException("Missing SUMMARY, DTSTART or DTEND");
                    }
                    int at = summary.lastIndexOf(" @ ");
                    if (at < 0) {
                        throw new BookingException("SUMMARY must end with ' @ Resource Name'");
                    }
                    String title = summary.substring(0, at).trim();
                    String resourceName = summary.substring(at + 3).trim();
                    Resource resource = CampusData.getInstance().findResource(resourceName);
                    if (resource == null) {
                        throw new BookingException("Unknown resource " + resourceName);
                    }
                    LocalDateTime start = LocalDateTime.parse(dtStart, ICS_FORMAT);
                    LocalDateTime end = LocalDateTime.parse(dtEnd, ICS_FORMAT);
                    CampusData.getInstance().getService().book(user, resource, new TimeSlot(start, end), title);
                    report.append("OK:      ").append(label).append(" (").append(dtStart).append(")\n");
                } catch (Exception e) {
                    report.append("FAILED:  ").append(label).append("  (").append(e.getMessage()).append(")\n");
                }
            } else if (inEvent) {
                if (line.startsWith("SUMMARY:")) summary = line.substring("SUMMARY:".length()).trim();
                else if (line.startsWith("DTSTART:")) dtStart = line.substring("DTSTART:".length()).trim();
                else if (line.startsWith("DTEND:")) dtEnd = line.substring("DTEND:".length()).trim();
            }
        }
        return report.toString();
    }
}
