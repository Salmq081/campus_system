package org.example;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Utilization and cancellation reports (used by the admin Reports tab)
class Reports {

    // one row per resource: Resource, Type, Booked, Cancelled, No-shows, Hours that day, Utilization that day
    public static List<String[]> utilization(LocalDate day) {
        List<String[]> rows = new ArrayList<>();
        for (Resource resource : CampusData.getInstance().getAllResources()) {
            int booked = 0;
            int cancelled = 0;
            int noShows = 0;
            long hoursThatDay = 0;

            for (Reservation r : CampusData.getInstance().getReservations()) {
                if (r.getResource() != resource) continue;
                String status = r.getStatus();
                if (status.equals("Cancelled")) {
                    cancelled++;
                } else if (status.equals("No-show")) {
                    noShows++;
                } else if (status.equals("Confirmed") || status.equals("Checked-in")) {
                    booked++;
                    if (r.getSlot().getStart().toLocalDate().equals(day)) {
                        hoursThatDay += r.getSlot().getHours();
                    }
                }
            }

            int openHours = resource.getCloseHour() - resource.getOpenHour();
            long percent = openHours > 0 ? hoursThatDay * 100 / openHours : 0;
            rows.add(new String[]{resource.getName(), resource.getType(), "" + booked, "" + cancelled,
                    "" + noShows, hoursThatDay + " h", percent + " %"});
        }
        return rows;
    }

    // users who cancelled at least 'limit' reservations
    public static String frequentCancellations(int limit) {
        Map<String, Integer> counts = new HashMap<>();
        for (Reservation r : CampusData.getInstance().getReservations()) {
            if (r.getStatus().equals("Cancelled")) {
                String name = r.getUser().getName();
                if (counts.containsKey(name)) {
                    counts.put(name, counts.get(name) + 1);
                } else {
                    counts.put(name, 1);
                }
            }
        }

        String text = "";
        for (String name : counts.keySet()) {
            if (counts.get(name) >= limit) {
                text += name + " cancelled " + counts.get(name) + " reservations\n";
            }
        }
        if (text.isEmpty()) {
            text = "Nobody cancelled " + limit + " or more reservations.";
        }
        return text;
    }
}
