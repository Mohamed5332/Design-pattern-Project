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

# System Integration — Facade + Command + MVC (User Side)

**Author:** Mohamed Ghoneem

## Overview
This module connects the team's subsystems behind one entry point and drives them from a user-side MVC layer.

1. **Facade Pattern**
   - `NonProfitFacade` — single entry point to users, beneficiary management (`ResourceDistribution`, `ImpactEvaluation`), the communication module (`NotificationService` with Email / SMS / `SocialMediaAdapter`), event registration and the `DatabaseConnection` Singleton. For example, `distributeResource(...)` creates the distribution, records it and marks the need as fulfilled in one call.

2. **Command Pattern** (Receiver = `NonProfitFacade`, Client = `UserController`)
   - `Command` — interface: `execute()`, `undo()`, `getDescription()`.
   - `SendNotificationCommand` — sends on a channel (`email` / `sms` / `social`); undo sends a correction.
   - `AddNeedCommand` — adds a beneficiary need; undo removes it.
   - `DistributeResourceCommand` — distributes a resource; undo records a reversal and restores the need.
   - `CommandInvoker` — runs commands and keeps the history for undo / redo.

3. **MVC (User Side)**
   - Model — the domain classes (`User`, `Beneficiary`, ...) reached through the facade.
   - `UserView` — console view; only displays data.
   - `UserController` — turns user actions into commands, calls the facade and updates the view.

## Running the Demo
```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out MohamedGhoneemDemo
```
