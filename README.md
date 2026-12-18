# Campus Facilities & Equipment Reservation System

Java Swing desktop application (Design Patterns project 3). Needs JDK 11 or newer. It uses only the Java standard library; no external libraries are required.

## Open it in IntelliJ
1. In IntelliJ choose *File > Open* and select this project folder (it is a Maven project, the code is in
   `src/main/java/org/example`, package `org.example`).
2. Run `Main` for the application, or `PatternDemo` for the console pattern scenarios.

Without an IDE:
`javac -d out src/main/java/org/example/*.java` then `java -cp out org.example.Main` (or `org.example.PatternDemo`).

## Demo accounts (password `1234`)
| Username | Role | Notes |
|---|---|---|
| admin | Admin | approvals, catalog editing, reports |
| sara  | Student | has Lab Safety + Equipment training |
| omar  | Student | no training, 2 cancellations, on a waitlist |
| hana  | Faculty | has training, gets emails |
| mona  | Staff | cannot use labs |

## Things worth trying in the demo
* **Waitlist / Observer:** log in as `sara`, cancel the *Study Room S1* booking. The next eligible person in the waitlist (`omar`) is notified first in FIFO order.
* **Proxy:** as `omar`, search tomorrow 9–11 and try to book *Electronics Lab* (blocked: needs Lab Safety training).
* **Strategy + State:** as `hana`, book a lab. As `admin`, press *Pass next check / approve* twice in *Approvals* (safety review, then admin).
* **Conflict prevention:** book an already reserved slot; eligible users are offered the waitlist (with FIFO queue positions shown in *Waitlist & Notifications*).
* **Release unused bookings:** as `admin`, press *Release unused reservations* in *Approvals* (it also runs automatically at every login). Confirmed bookings not checked in within the resource's check-in grace window (15 min for study/meeting rooms, 30 min for labs/equipment) become *No-show* and notify waitlisted users.
* **Catalog editing:** as `admin`, in *Catalog* rename, delete, edit capacity/hours/check-in window/training/policy, change type, or add/remove maintenance periods. Adding maintenance overlapping active bookings offers to cancel them and notify affected users.
* **Calendar:** *Export my calendar* writes RFC 5545 `calendar_export.ics`; *Import events* imports either CSV lines or `.ics` `VEVENT` blocks.

Files in `docs/`: three UML class diagrams (PlantUML sources `.puml` and the rendered `.png` files). See `PATTERNS.md` for the pattern matrix.

To redraw the PNGs: `plantuml -tpng docs/*.puml` (or paste a `.puml` file into plantuml.com).
