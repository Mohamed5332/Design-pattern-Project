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

## Placeholder classes for teammates
`Donor`, `Volunteer`, `VolunteerTask`, `Event`, `Subject`, `Donation`, `DonationFactory`, `OnlineDonation` and `OnlineDonationFactory` are minimal placeholders so the system compiles and runs now. Replace each file with the real implementation from its owner (keep the public methods used by the commands).

## Running the Demo
```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out MohamedGhoneemDemo
```
