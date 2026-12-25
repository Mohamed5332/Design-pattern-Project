# Non-Profit Organization Management System — Communication & Beneficiary Module

**CSE336 Project Implementation (Java)**  
**Author:** Mohamed Magdy

## Overview
This module implements two core subsystems and two GoF design patterns from the Non-Profit Organization Management System UML Class Diagram:

1. **Communication Module (`Strategy Pattern` + `Adapter Pattern`)**
   - `CommunicationStrategy` — Common strategy & target interface (`send(User, String)`).
   - `NotificationService` — Strategy Context supporting dynamic runtime channel switching via `setStrategy(...)`.
   - `EmailStrategy` — Sends formatted email notifications via SMTP.
   - `SmsStrategy` — Sends concise SMS alerts via an SMS gateway.
   - `ExternalSocialMediaAPI` — Third-party social media SDK (`publishPost(text, channel)`).
   - `SocialMediaAdapter` — Object Adapter translating `CommunicationStrategy.send(...)` into `ExternalSocialMediaAPI.publishPost(...)`.

2. **Beneficiary Management Core**
   - `Beneficiary` — Stores beneficiary profile, address, active needs (`updateNeeds`), resource distributions, and impact evaluations.
   - `ResourceDistribution` — Tracks delivery of resources/services and persists records via `DatabaseConnection` (Singleton).
   - `ImpactEvaluation` — Monitors and evaluates program impact (`calculateImpact()`).

## Project Structure
- `src/` — All Java source files + `MohamedMagdyDemo.java` verification runner.
- `Mohamed_Magdy_Task_Guide.pdf` — Detailed class mapping & oral discussion guide.

## Running the Demo
Open the project in **IntelliJ IDEA** and run `MohamedMagdyDemo.main()`, or via terminal:
```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out MohamedMagdyDemo
```

---

# Facade + Command + MVC (User Side) — System Integration

**Author:** Mohamed Ghoneem — Page 1 & Page 2 of the UML Class Diagram (8 classes)

## Overview
Request flow: `UserView` -> `MainController` -> `NonProfitFacade` -> `ActionInvoker` -> `Command` -> subsystem.

1. **MVC (User Side)** — Page 1
   - `UserView` — shows the current user's dashboard (`displayDashboard()`, `showMessage()`) and sends the user's requests to the controller.
   - `MainController` — validates requests and forwards them to the facade (`handleDonation`, `handleEventRegistration`, `handleVolunteerAssign`).
   - Model — the domain classes (`User`, `Donor`, `Volunteer`, `Beneficiary`, `Donation`, `Event`, ...).

2. **Facade Pattern** — Page 1
   - `NonProfitFacade` — one entry point to the whole system: `processDonation`, `assignVolunteerToTask`, `registerForEvent`, `distributeResource`, `sendNotification`. Undoable actions go through its `ActionInvoker`.

3. **Command Pattern** — Page 2
   - `Command` — interface: `execute()`, `undo()`.
   - `ActionInvoker` — runs commands, keeps `history`, `undoLastCommand()`.
   - `MakeDonationCommand` — processes a donation (undo = refund).
   - `RegisterEventCommand` — registers a user for an event and subscribes them to updates (undo = cancel).
   - `AssignVolunteerCommand` — assigns a volunteer to a task (undo = restore the previous volunteer).

## Running the Whole System
`Main` connects all the modules in one run: admin pages, donations, beneficiary support, the event with its volunteers, notifications, the volunteer list and the reports. It also shows refused requests, such as a non-admin user, a zero donation, a full event and a used ticket.
```bash
javac -encoding UTF-8 -d out src/*.java

# Windows (PowerShell / CMD) — saves everything to nonprofit.db
java -cp "out;lib/*" Main

# Linux / macOS
java -cp "out:lib/*" Main
```
Running `java -cp out Main` (without `lib/*`) also works, but nothing is saved: `DatabaseConnection` only prints the SQL.

## Running the Demo
```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out MohamedGhoneemDemo
```

## Graphical User Interface (Swing)
`NonProfitGUI` is a desktop window for the whole system, with 7 tabs: **Users, Donations, Events, Volunteers, Beneficiaries, Notifications, Admin & Reports**. Every button goes through the same layers as `Main` (`UserView` -> `MainController` -> `NonProfitFacade` -> `ActionInvoker` -> `Command`, and `AdminController` -> `AdminServiceProxy` for admin actions). A console panel at the bottom shows what the patterns print (Observer updates, e-mail / SMS / social posts, saved SQL), and **Undo last action** undoes the last command.
```bash
javac -encoding UTF-8 -d out src/*.java

# Windows (PowerShell / CMD)
java -cp "out;lib/*" NonProfitGUI

# Linux / macOS
java -cp "out:lib/*" NonProfitGUI
```

---

# State + Observer — Event Management (Ticketing & Attendance)

**Author:** Zakaria Alaa Eisa — Page 3 of the UML Class Diagram (8 classes)

## Overview
1. **State Pattern**
   - `Event` — the context. It delegates registration and attendance rules to its current state and moves forward with `nextState()`.
   - `EventState` — interface: `handleRegistration`, `handleAttendance`, `nextState`.

   | State | Registration | Attendance | Next state |
   |---|---|---|---|
   | `PlannedState` | open until the event is full | not yet | `OngoingState` |
   | `OngoingState` | closed | open | `CompletedState` |
   | `CompletedState` | closed | closed | none |

2. **Observer Pattern**
   - `Subject` — `attach`, `detach`, `notifyObservers`. Implemented by `Event` and `Donation`.
   - `Observer` — `update(msg)`. Implemented by `User`, so every user role can be notified.
   - Attached users are notified by `updateEvent()`, `sendReminders()` and every state change.

3. **Ticketing & Attendance**
   - `EventRegistration` — links one user to one event; `issueTicket()`, `markAttendance()`.
   - `Event.checkIn(ticketCode)` — checks a ticket at the door. Unknown and already used tickets are rejected.

## Running the Demo
```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out ZakariaEisaDemo
```

---

# Factory Method + Decorator — Donation Management

**Author:** Mahmoud Nashaat  
**Student ID:** 22P0126  
**Course:** CSE336  
**Team:** 13  

## Overview
The Donation Management Module handles donor profiles, polymorphic donation creation, donation processing, and dynamic receipt generation. It uses the **Factory Method** pattern to create different donation types without coupling callers to concrete classes, and the **Decorator** pattern to compose optional receipt features at runtime.

## Factory Method Pattern
The Factory Method pattern defines an abstract creation contract in `DonationFactory` while letting concrete subclasses decide which `Donation` product to instantiate. This keeps `UserView`, `MainController`, and `NonProfitFacade` independent of concrete payment or gift types, centralizes unique sequential donation ID generation, and makes adding future donation methods possible by introducing a new product and factory subclass without modifying existing callers.

| Factory Method Role | Classes |
|---|---|
| Product | `Donation` |
| Concrete Products | `OnlineDonation`, `CheckDonation`, `InKindDonation` |
| Creator | `DonationFactory` |
| Concrete Creators | `OnlineDonationFactory`, `CheckDonationFactory`, `InKindDonationFactory` |

## Decorator Pattern
The Decorator pattern attaches additional sections to a `Receipt` dynamically through object composition rather than subclass proliferation. Because `BasicReceipt` and every concrete decorator implement the same `Receipt` interface, decorators can be applied individually or stacked in any combination without mutating the underlying receipt object.

| Decorator Role | Classes |
|---|---|
| Component | `Receipt` |
| Concrete Component | `BasicReceipt` |
| Abstract Decorator | `ReceiptDecorator` |
| Concrete Decorators | `TaxDocumentDecorator`, `ThankYouDecorator` |

## Donor Management
`Donor` extends `User` and tracks each donor's classification (`donorType`), insertion-ordered donation history (`getDonationHistory()`), and cumulative donated amount (`getTotalDonated()`). History access returns an unmodifiable list to prevent external mutation, `addDonation()` rejects null or foreign donations and prevents duplicate entries or conflicting IDs, and `removeDonation()` recalculates the total from remaining records so undo operations stay consistent and restore exact zero when empty.

## System Integration
The module plugs directly into the shared application workflow:
- **MVC & Facade:** `UserView.donate()` forwards requests through `MainController` to `NonProfitFacade.processDonation()`, which delegates object creation to `DonationFactory`.
- **Command:** `MakeDonationCommand` executes `processDonation()`, updates `Donor` history, logs persistence, and supports LIFO refunds through `ActionInvoker.undoLastCommand()`.
- **Observer:** `Donation` implements `Subject`, attaching the `Donor` (via `User implements Observer`) and safely notifying observers on receipt and refund events.
- **DatabaseConnection (Singleton):** Database inserts and refund updates are simulated via SQL console logging in `DatabaseConnection`.
- **Simulated Tax Data:** The tax ID (`DEMO-TAX-ID-0000`) and deductible amounts shown on generated receipts are fictional values used strictly for academic demonstration, not real-world tax calculations.

## Running the Demo
```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out MahmoudNashaatDemo
```

## Demonstrated Scenarios
- Initializes the MVC, Facade, and `Donor` setup and verifies an empty starting history (`$0.00`).
- Processes an Online donation (`$100.00`), a Check donation (`$250.00`), and an In-Kind donation (`$150.00`) through `UserView.donate()` for a combined total of `$500.00`.
- Demonstrates standalone progressive `Receipt` decoration (`BasicReceipt` -> `TaxDocumentDecorator` -> `ThankYouDecorator`) and inspects automatically generated receipts stored on each processed donation.
- Verifies validation against negative/zero amounts, blank check numbers, blank item descriptions, and null wrapped receipts without altering donor history.
- Executes three consecutive `UserView.undo()` operations in LIFO order (`$500.00` -> `$350.00` -> `$100.00` -> `$0.00`) with live Observer notifications and simulated refund SQL logging.

---

# Iterator + Template Method — Volunteers and Reports

**Author:** Kareem Younis (22P0136)

## Overview
1. **Iterator Pattern**
   - `Aggregate` / `VolunteerCollection` — stores the volunteers and creates the iterator.
   - `Iterator` / `VolunteerIterator` — visits the volunteers one by one without exposing the list.

2. **Template Method Pattern**
   - `ReportGenerator` — the final `generateReport()` calls `fetchData()`, `formatContent()` and `exportReport()` in that order.
   - `DonationReportGenerator`, `ImpactReportGenerator` — implement the first two steps.

3. **Volunteer Management**
   - `Volunteer`, `VolunteerTask`, `VolunteerCertificate` — tasks, logged hours and certificates.

## Running the Demo
```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out KareemYounisDemo
```

---

# Database Persistence (Embedded SQLite — Singleton)

`DatabaseConnection` (Singleton) connects to an embedded SQLite database (`nonprofit.db`, no server or password required) initialized automatically from `schema.sql` with 7 tables: `LookupTable`, `Users`, `donations` (including `status`), `resource_distributions`, `events`, `event_registrations`, and `impact_evaluations`.

## Setup & Driver
- **Schema script:** `schema.sql` in the project root defines all tables (`CREATE TABLE IF NOT EXISTS ...`).
- **JDBC Driver:** `lib/sqlite-jdbc-3.47.1.0.jar` (plus `slf4j-api` and `slf4j-nop` in `lib/`) is bundled in the repository — no external installation or database password is needed.

## Running with Real SQLite Persistence
```bash
javac -encoding UTF-8 -d out src/*.java

# Windows (PowerShell / CMD)
java -cp "out;lib/*" Main

# Linux / macOS
java -cp "out:lib/*" Main
```
- **Auto-continuing IDs:** `DonationFactory`, `RegisterEventCommand`, and `NonProfitFacade` query `DatabaseConnection.getInstance().getNextId(...)` so repeated runs continue from the highest saved ID in SQLite without duplicate-key collisions.
- **SQL Escaping (`PreparedStatement`):** `DatabaseConnection.executePreparedUpdate(...)` and `queryPreparedRows(...)` use parameterized `PreparedStatement` queries (used in `ImpactEvaluation` and `ResourceDistribution` so text like `"Mona's family"` saves safely).
- **Reading Data Back:** Use `LookupTable.loadFromDatabase(category)`, `DatabaseConnection.getInstance().loadLookupEntries(category)`, `queryRows(sql)`, or `getDatabaseSummary()` to load and verify persisted rows.
- **Graceful Fallback:** If run without `lib/*` (e.g., `java -cp out Main`), `DatabaseConnection` automatically falls back to SQL console logging so all demos continue working without errors.

---

# Final Deliverables (Documentation)

| File | Contents |
|---|---|
| `docs/NPO_Class_Diagram_Final.pdf` | Final UML class diagram (5 pages) — matches the code on `main`, including `Main`, `NonProfitGUI` and the database layer |
| `docs/Team13_Final_Report.pdf` | Final report — requirements, architecture, class diagram, all 13 patterns, admin pages, core modules, database, GUI and test results |
| `docs/diagram_source/` | Source of the class diagram (`pages.py`); run `build_diagram.sh` to regenerate the PDF |
