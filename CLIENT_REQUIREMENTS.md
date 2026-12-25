# Client Requirements Document

**Project:** Non-Profit Organization Management System (CSE336 — Team 13)  
**Prepared By:** Mohamed Magdy (`22P0127`)  
**Date:** 25 December 2026  

---

## 1. Overview & Collection Method

> **Note on Source / Collection Method:** Direct interviews with external individuals were not conducted. Instead, these requirements were gathered through **online research into standard Non-Profit Organization (NPO) workflows and AI-assisted domain analysis (ChatGPT)**, modeled around three representative NPO stakeholder personas answering:  
> *"What does this role typically need from a Non-Profit Organization Management System?"*

| Persona | Role | Primary Focus |
|---|---|---|
| **Persona 1 (Representative)** | **Donor** | Flexible donation options, donation history tracking, and timely updates |
| **Persona 2 (Representative)** | **Volunteer** | Event registration and attendance, skill-based task assignment, hours & certificates |
| **Persona 3 (Representative)** | **Charity Staff / Admin** | Beneficiary aid management, access-controlled admin tools, volunteer directory, and reliable data persistence |

---

## 2. Requirements Traceability Matrix

Each requirement below includes its **number**, **stakeholder role**, **what they need**, **which UML / code classes cover it**, and its **coverage status**.

| Req # | Requested By | Requirement (What They Need) | Covering Classes (UML & Code) | Status |
|---|---|---|---|---|
| **REQ-01** | Donor | Ability to donate through multiple methods: online payment, bank check, or in-kind physical items. | `DonationFactory`, `OnlineDonationFactory`, `CheckDonationFactory`, `InKindDonationFactory`, `Donation`, `OnlineDonation`, `CheckDonation`, `InKindDonation`, `NonProfitFacade`, `MainController`, `UserView` | Covered |
| **REQ-02** | Donor | Ability to view personal donation history and the cumulative total amount donated over time. | `Donor` (`getDonationHistory()`, `totalDonated`), `Donation` (`getDetails()`) | Covered |
| **REQ-03** | Donor | Receive notifications and status updates regarding donations and registered events via Email or SMS. | `Subject`, `Observer`, `User`, `Donation`, `Event`, `NotificationService`, `CommunicationStrategy`, `EmailStrategy`, `SmsStrategy` | Covered |
| **REQ-04** | Donor | Set up recurring monthly automatic donations without having to re-submit payment details every month. | *None (deferred — see Section 3)* | **Not Covered** |
| **REQ-05** | Volunteer | Register for upcoming charity events, receive an event ticket, and check in for attendance based on the event lifecycle (Planned → Ongoing → Completed). | `Event`, `EventRegistration` (`issueTicket()`, `markAttendance()`), `EventState`, `PlannedState`, `OngoingState`, `CompletedState`, `RegisterEventCommand`, `ActionInvoker`, `NonProfitFacade`, `MainController` | Covered |
| **REQ-06** | Volunteer | Be assigned to volunteer tasks aligned with recorded skills and availability, with support for reassigning or undoing an assignment. | `Volunteer` (`getSkills()`, `getAvailability()`), `VolunteerTask` (`assignVolunteer()`), `AssignVolunteerCommand`, `ActionInvoker`, `NonProfitFacade`, `MainController` | **Partially Covered** *(checks skills only; availability is stored on `Volunteer` but not enforced on assignment)* |
| **REQ-07** | Volunteer | Log completed volunteer hours on assigned tasks and earn an official volunteer certificate reflecting total hours served. | `Volunteer` (`logHours()`, `addCertificate()`), `VolunteerTask` (`recordHours()`), `VolunteerCertificate` (`generateCertificate()`) | Covered |
| **REQ-08** | Charity Staff / Admin | Register beneficiary profiles with addresses and active needs, and record the distribution of resources (food parcels, medical aid, supplies) to each beneficiary. | `Beneficiary` (`updateNeeds()`), `ResourceDistribution` (`recordDistribution()`), `NonProfitFacade` (`distributeResource()`), `DatabaseConnection` | Covered |
| **REQ-09** | Charity Staff / Admin | Restrict administrative operations (managing CRUD lookup tables, user accounts, and admin reports) exclusively to authorized Admin users while blocking non-admins (e.g., Donors). | `Admin`, `AdminView`, `AdminController`, `AdminService`, `RealAdminService`, `AdminServiceProxy`, `LookupTable` | Covered |
| **REQ-10** | Charity Staff / Admin | Browse and iterate over all registered volunteers cleanly without exposing the internal collection storage. | `Aggregate`, `Iterator`, `VolunteerCollection`, `VolunteerIterator`, `Volunteer` | Covered |
| **REQ-11** | Charity Staff / Admin | Persist organizational records (donations, resource distributions, lookup entries, impact evaluations) permanently in a real database rather than only printing simulated SQL queries. | `DatabaseConnection` *(simulated SQL logging only — see Section 3)* | **Not Covered** |

---

## 3. Rationale for Partially Covered & Uncovered Requirements

The team reviewed the gaps identified from stakeholder feedback and documented the scope decisions below rather than expanding beyond the agreed Phase 2 UML design:

- **`REQ-06` — Volunteer Availability Validation (Partially Covered):** `VolunteerTask.assignVolunteer()` enforces matching the volunteer's `skills` against `requiredSkill`, while `Volunteer.availability` is stored as a free-text profile field for coordinator reference rather than parsed for automated schedule-conflict checks.
- **`REQ-04` — Recurring Monthly Automatic Donations (Not Covered):** Deferred as future work. The approved Phase 2 UML diagram focuses on polymorphic one-time donations (`OnlineDonation`, `CheckDonation`, `InKindDonation`) via the Factory Method pattern; recurring subscriptions require an external payment scheduler outside the course prototype scope.
- **`REQ-11` — Persistent Real Database Storage (Not Covered):** Intentionally out of scope for this console prototype. `DatabaseConnection` demonstrates the Singleton pattern by centralizing and logging SQL statements so the project compiles and runs out-of-the-box with standard JDK only (no external JDBC driver or database server setup required).
