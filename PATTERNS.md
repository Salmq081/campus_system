# Pattern Documentation – Campus Facilities & Equipment Reservation System

9 GoF patterns are used (3 creational, 3 structural, 3 behavioral). Every one of them is used by the real
application, not only by the demo. The UML class diagrams are in `docs/` (three views).

## Pattern matrix

| # | Pattern (category) | Design problem | Participating classes | Usage scenario in the app | Benefit / trade-off |
|---|---|---|---|---|---|
| 1 | **Singleton** (creational) | Users, reservations, the catalog and the services must be shared by every screen. Two copies would give two different "campuses". | `CampusData` | Every panel calls `CampusData.getInstance()` to read and change the same data. | + One consistent source of truth. − Global state, harder to unit-test. |
| 2 | **Factory Method** (creational) | The admin form must create four kinds of resources while keeping each resource type's creation rules in its own factory. | `ResourceFactory` (creator), `StudyRoomFactory`, `LaboratoryFactory`, `MeetingRoomFactory`, `EquipmentFactory`, `Resource` and its 4 subclasses | Catalog → *Add room / equipment*; also used by `SampleData`. | + New resource type = new subclass + new factory. − More small classes. |
| 3 | **Builder** (creational) | A reservation has many parts (user, resource, slot, purpose, id); a constructor with all of them is error-prone. | `ReservationBuilder`, `Reservation` | `ReservationManager.book()` builds each reservation step by step and the builder rejects incomplete ones. | + Readable creation, validation in one place. − Extra class. |
| 4 | **Composite** (structural) | Campus → building → floor → room/equipment is a tree; the same operations must work on one item or a whole building. | `CampusNode`, `Location` (composite), `Resource` (leaf) + subclasses | Catalog tab builds the tree, shows details, renames nodes through the same `CampusNode` methods and removes or replaces them through the parent `Location` (`remove` / `replace`); `getResources()` returns every bookable resource below any node. | + Uniform treatment of single items and groups, no `instanceof` anywhere. − A leaf must still implement `add`, it just refuses. |
| 5 | **Proxy** (structural, protection proxy) | Eligibility rules (role, max hours, training) must be checked before every booking without mixing them into the booking logic. | `ReservationService` (interface), `EligibilityProxy`, `ReservationManager` (real service) | A student without *Lab Safety* training is blocked from booking the lab; a student cannot book 5 hours or a meeting room. | + Access control separated from business logic. − One more layer of calls. |
| 6 | **Decorator** (structural) | Notifications must always reach the in-app inbox, and optionally also email and/or SMS depending on the user. | `Notifier`, `InAppNotifier`, `NotifierDecorator`, `EmailDecorator`, `SmsDecorator`, `Notifications` | Waitlist tab → tick *email* / *SMS*; each message is then wrapped in the chosen decorators. | + Channels combine freely without a class per combination. − Order of wrapping matters. |
| 7 | **Strategy** (behavioral) | Different resources need different approval rules (instant, admin, safety review + admin) that can change at runtime. | `ApprovalPolicy`, `AutoApproval`, `AdminApproval`, `SafetyReviewApproval`, `Resource` | Study rooms confirm immediately, meeting rooms need the admin, labs need safety review then admin. Admin can swap a policy in *Edit resource*. | + Rules are interchangeable, no big `if/else`. − Client must know which policy to choose. |
| 8 | **State** (behavioral) | A reservation allows different actions depending on where it is in its life (a checked-in booking cannot be cancelled, a rejected one cannot be approved). | `Reservation` (context), `ReservationState`, `PendingState`, `ConfirmedState`, `CheckedInState`, `CancelledState`, `RejectedState`, `NoShowState` | Pending → (checks) → Confirmed → Checked-in; or Cancelled / Rejected / No-show. Invalid actions show an error. | + Lifecycle rules live in one class per state. − Many small classes. |
| 9 | **Observer** (behavioral) | When a reservation changes, other parts (notifications, waitlist) must react without the booking code knowing them. | `ReservationObserver`, `ReservationManager` (subject), `NotificationObserver`, `WaitlistManager` | Cancel / reject / no-show / move makes a slot available → the next eligible person in the waitlist is notified first; later people wait for the next opening. The owner is notified of every status change. | + Loose coupling, new observers can be added. − Update order is not guaranteed. |

## Runnable scenarios
Run `PatternDemo.java` (no GUI). It prints one scenario per pattern, in this order: Singleton, Factory Method, Builder, Composite, Strategy, Proxy, State, Observer, Decorator.

## Requirement → where it is implemented

| Module | Where |
|---|---|
| Accounts, roles & eligibility | `User`, `Role`, `LoginFrame`, `EligibilityProxy` |
| Resource catalog & hierarchy | `Resource.java` (composite), `CatalogPanel` (add / rename / delete / edit / change type / add and remove maintenance) |
| Search, availability & reservations | `SearchPanel`, `MyReservationsPanel`, `ReservationManager.findSlotProblem()` (blocks overlaps, closed hours, maintenance) |
| Approval rules & lifecycles | `ApprovalPolicy.java`, `Reservation.java` (states), `AdminPanel` |
| Waitlists, check-in & notifications | `WaitlistManager`, `WaitlistPanel`, check-in / no-show buttons, `ReservationManager.releaseUnused()` (automatic release 15 minutes after the start, run at every login and from the admin tab), `Notifier.java` |
| Calendar sync & utilization | `CalendarPanel`, `CalendarSync`, `ReportsPanel`, `Reports` |
