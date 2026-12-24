# Client Requirements Document

**Project:** Non-Profit Organization Management System (CSE336 — Team 13)  
**Prepared By:** Mohamed Magdy (`22P0127`)  
**Date:** 24 December 2026  

---

## 1. Overview & Stakeholders Consulted

To ensure the Non-Profit Organization Management System addresses practical needs, requirements were collected across **three distinct stakeholder perspectives** by asking:  
> *"What would you need from a Non-Profit Organization Management System?"*

| Stakeholder # | Role | Primary Focus |
|---|---|---|
| **Stakeholder 1** | **Donor** | Flexible donation options, donation history tracking, and timely updates |
| **Stakeholder 2** | **Volunteer** | Event registration and attendance, skill-based task assignment, hours & certificates |
| **Stakeholder 3** | **Charity Staff / Admin** | Beneficiary aid management, access-controlled admin tools, volunteer directory, and reliable data persistence |

---

## 2. Requirements Traceability Matrix

Each confirmed requirement below includes its **number**, **who asked for it**, **what they need**, **which UML / code classes cover it**, and its **coverage status**.

| Req # | Requested By | Requirement (What They Need) | Covering Classes (UML & Code) | Status |
|---|---|---|---|---|
| **REQ-01** | Stakeholder 1 (Donor) | Ability to donate through multiple methods: online payment, bank check, or in-kind physical items. | `DonationFactory`, `OnlineDonationFactory`, `CheckDonationFactory`, `InKindDonationFactory`, `Donation`, `OnlineDonation`, `CheckDonation`, `InKindDonation`, `NonProfitFacade`, `MainController`, `UserView` | Covered |
| **REQ-02** | Stakeholder 1 (Donor) | Ability to view personal donation history and the cumulative total amount donated over time. | `Donor` (`getDonationHistory()`, `totalDonated`), `Donation` (`getDetails()`) | Covered |
| **REQ-03** | Stakeholder 1 (Donor) | Receive notifications and status updates regarding donations and registered events via Email or SMS. | `Subject`, `Observer`, `User`, `Donation`, `Event`, `NotificationService`, `CommunicationStrategy`, `EmailStrategy`, `SmsStrategy` | Covered |
| **REQ-04** | Stakeholder 1 (Donor) | Set up recurring monthly automatic donations without having to re-submit payment details every month. | *None (not modeled in current UML or code)* | **Not Covered** |
| **REQ-05** | Stakeholder 2 (Volunteer) | Register for upcoming charity events, receive an event ticket, and check in for attendance based on the event lifecycle (Planned → Ongoing → Completed). | `Event`, `EventRegistration` (`issueTicket()`, `markAttendance()`), `EventState`, `PlannedState`, `OngoingState`, `CompletedState`, `RegisterEventCommand`, `ActionInvoker`, `NonProfitFacade`, `MainController` | Covered |
| **REQ-06** | Stakeholder 2 (Volunteer) | Be assigned to volunteer tasks aligned with recorded skills and availability, with support for reassigning or undoing an assignment. | `Volunteer`, `VolunteerTask` (`assignVolunteer()`), `AssignVolunteerCommand`, `ActionInvoker`, `NonProfitFacade`, `MainController` | Covered |
| **REQ-07** | Stakeholder 2 (Volunteer) | Log completed volunteer hours on assigned tasks and earn an official volunteer certificate reflecting total hours served. | `Volunteer` (`logHours()`), `VolunteerTask` (`recordHours()`), `VolunteerCertificate` (`generateCertificate()`) | Covered in UML *(completion in progress — Volunteer module)* |
| **REQ-08** | Stakeholder 3 (Charity Staff / Admin) | Register beneficiary profiles with addresses and active needs, and record the distribution of resources (food parcels, medical aid, supplies) to each beneficiary. | `Beneficiary` (`updateNeeds()`), `ResourceDistribution` (`recordDistribution()`), `NonProfitFacade` (`distributeResource()`), `DatabaseConnection` | Covered |
| **REQ-09** | Stakeholder 3 (Charity Staff / Admin) | Restrict administrative operations (managing CRUD lookup tables, user accounts, and admin reports) exclusively to authorized Admin users while blocking non-admins (e.g., Donors). | `Admin`, `AdminView`, `AdminController`, `AdminService`, `RealAdminService`, `AdminServiceProxy`, `LookupTable` | Covered in UML *(implementation in progress — Admin/Proxy module)* |
| **REQ-10** | Stakeholder 3 (Charity Staff / Admin) | Browse and iterate over all registered volunteers cleanly without exposing the internal collection storage. | `Aggregate`, `Iterator`, `VolunteerCollection`, `VolunteerIterator`, `Volunteer` | Covered in UML *(implementation in progress — Iterator module)* |
| **REQ-11** | Stakeholder 3 (Charity Staff / Admin) | Persist organizational records (donations, resource distributions, lookup entries, impact evaluations) permanently in a real database rather than only printing simulated SQL queries. | `DatabaseConnection` *(currently logs SQL statements to stdout without persisting to a database)* | **Not Covered** |
