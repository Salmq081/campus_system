package org.example;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// A period of time (used by reservations, waitlist entries and maintenance)
class TimeSlot {
    private LocalDateTime start;
    private LocalDateTime end;

    public TimeSlot(LocalDateTime start, LocalDateTime end) {
        this.start = start;
        this.end = end;
    }

    // Example: TimeSlot.of(date, 10, 12) means 10:00 -> 12:00 on that date
    public static TimeSlot of(LocalDate date, int startHour, int endHour) {
        LocalDateTime midnight = date.atStartOfDay();
        return new TimeSlot(midnight.plusHours(startHour), midnight.plusHours(endHour));
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public int getStartHour() {
        return start.getHour();
    }

    public int getEndHour() {
        return (int) Duration.between(start.toLocalDate().atStartOfDay(), end).toHours();
    }

    public long getHours() {
        return Duration.between(start, end).toHours();
    }

    public boolean overlaps(TimeSlot other) {
        return start.isBefore(other.end) && other.start.isBefore(end);
    }

    @Override
    public String toString() {
        DateTimeFormatter time = DateTimeFormatter.ofPattern("HH:mm");
        return start.toLocalDate() + " " + start.format(time) + "-" + end.format(time);
    }
}
