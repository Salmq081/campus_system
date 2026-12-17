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
* **Waitlist / Observer:** log in as `sara`, cancel the *Study Room S1* booking. The next eligible person in the waitlist is notified first.
* **Proxy:** as `omar`, search tomorrow 9–11 and try to book *Electronics Lab* (needs Lab Safety training).
* **Strategy + State:** as `hana`, book a lab. As `admin`, press *Pass next check* twice in *Approvals* (safety review, then admin).
* **Conflict prevention:** book an already reserved slot; you are offered the waitlist.
* **Release unused bookings:** as `admin`, press *Release unused reservations* in *Approvals* (it also runs at every login). Confirmed bookings not checked in 15 minutes after their start become *No-show*.
* **Catalog editing:** as `admin`, in *Catalog* rename, delete, change the type of, or add / remove a maintenance period of an item. An item with active reservations cannot be deleted, and an item with any reservations cannot change type.
* **Calendar:** *Export my calendar* writes `calendar_export.ics`; *Import events* books a list of mock events.

Files in `docs/`: three UML class diagrams (PlantUML sources `.puml` and the rendered `.png` files). See `PATTERNS.md` for the pattern matrix.

To redraw the PNGs: `plantuml -tpng docs/*.puml` (or paste a `.puml` file into plantuml.com).
