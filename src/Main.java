import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Task Owner: Mohamed Ghoneem
 * Module: System Integration — runs the whole system from start to end.
 *
 * One story that passes through every module, using the views and controllers:
 *   admin pages -> donations -> beneficiaries -> event and volunteers -> notifications -> reports.
 */
public class Main {
    // One facade and one controller are shared by all user screens.
    private static final NotificationService notifications =
            new NotificationService(new EmailStrategy("smtp.nonprofit-org.eg"));
    private static final NonProfitFacade facade = new NonProfitFacade(notifications);
    private static final MainController controller = new MainController(facade);

    private static final Admin admin =
            new Admin(1, "Omar Admin", "omar@example.com", "+201000000000", "SUPER_ADMIN");
    private static final Donor donor =
            new Donor(101, "Ahmed Ali", "ahmed@example.com", "+201000000001", "Individual");
    private static final Volunteer sara =
            new Volunteer(201, "Sara Nabil", "sara@example.com", "+201000000002",
                    Arrays.asList("First Aid", "Logistics"), "Weekends");
    private static final Volunteer youssef =
            new Volunteer(202, "Youssef Adel", "youssef@example.com", "+201000000003",
                    Arrays.asList("Teaching"), "Evenings");
    private static final Beneficiary mona =
            new Beneficiary(301, "Mona Hassan", "mona@example.com", "+201000000004", "14 El-Tahrir St, Cairo");

    private static final UserView donorView = new UserView(donor, controller);
    private static final UserView saraView = new UserView(sara, controller);
    private static final UserView youssefView = new UserView(youssef, controller);
    private static final AdminView adminView = createAdminView(admin);

    public static void main(String[] args) {
        System.out.println("NON-PROFIT ORGANIZATION MANAGEMENT SYSTEM — Team 13");

        runAdminPages();
        runDonations();
        runBeneficiarySupport();
        runEventAndVolunteers();
        runNotifications();
        runVolunteerList();
        runReports();

        section("End: final dashboards");
        donorView.displayDashboard();
        saraView.displayDashboard();
        new UserView(mona, controller).displayDashboard();
        System.out.println("\nSYSTEM RUN COMPLETED");
    }

    /** MVC (admin side), Proxy, Singleton, CRUD lookup tables. */
    private static void runAdminPages() {
        section("1. Admin pages (MVC, Proxy, Singleton, CRUD lookup)");
        adminView.displayAdminPages();

        // New IDs continue after the entries already saved in the database.
        int firstId = LookupTable.nextLookupId();
        LookupTable fundraiser = new LookupTable(firstId, "Event Type", "Fundraiser");
        LookupTable workshop = new LookupTable(firstId + 1, "Event Type", "Workshop");
        adminView.manageLookup("CREATE", fundraiser);
        adminView.manageLookup("CREATE", workshop);
        fundraiser.setValue("Charity Fundraiser");
        adminView.manageLookup("UPDATE", fundraiser);
        adminView.manageLookup("DELETE", workshop);
        adminView.displayLookupManager();

        for (User user : Arrays.asList(donor, sara, youssef, mona)) {
            adminView.manageUser(user);
        }

        // The proxy stops anyone who is not an admin.
        AdminController donorAccess = createAdminController(donor);
        expectRefusal(() -> donorAccess.manageLookup("CREATE", new LookupTable(firstId + 2, "Event Type", "Party")));
    }

    /** MVC (user side), Facade, Command, Factory Method, Decorator, Observer. */
    private static void runDonations() {
        section("2. Donations (Facade, Command, Factory Method, Decorator, Observer)");
        donorView.donate(new OnlineDonationFactory(), 100);
        donorView.donate(new CheckDonationFactory("CHK-5501", "National Bank of Egypt"), 250);
        donorView.donate(new InKindDonationFactory("Office chairs"), 150);
        donorView.donate(new OnlineDonationFactory(), 0); // rejected by the controller

        System.out.println("\nReceipt of the first donation (basic receipt + tax document + thank you):");
        System.out.println(donor.getDonationHistory().get(0).getReceipt().generateContent());

        System.out.println("\nThe donor cancels the last donation:");
        donorView.undo();
        donorView.displayDashboard();
    }

    /** Facade and beneficiary management. */
    private static void runBeneficiarySupport() {
        section("3. Beneficiary support (Facade)");
        mona.updateNeeds("Winter Blankets");
        mona.updateNeeds("Food Parcel");
        System.out.println("Needs before: " + mona.getNeeds());
        facade.distributeResource(mona, "Winter Blankets", 3);
        System.out.println("Needs after : " + mona.getNeeds());
    }

    /** State, Observer, Command, tickets, volunteer tasks and certificates. */
    private static void runEventAndVolunteers() {
        section("4. Event and volunteers (State, Observer, Command)");
        Event bazaar = new Event(1, "Winter Charity Bazaar", "Charity Fundraiser", "Cairo Community Hall", 2);
        VolunteerTask firstAid = new VolunteerTask(11, "First Aid Desk", "First Aid", bazaar);

        System.out.println("State: " + bazaar.getState());
        donorView.registerFor(bazaar);
        saraView.registerFor(bazaar);
        youssefView.registerFor(bazaar); // rejected: the event is full

        youssefView.volunteerFor(firstAid); // rejected: missing skill
        saraView.volunteerFor(firstAid);
        bazaar.sendReminders();

        String saraTicket = sara.getRegistrations().get(0).issueTicket();
        expectRefusal(() -> bazaar.checkIn(saraTicket)); // the event has not started
        bazaar.nextState();
        bazaar.checkIn(saraTicket);
        expectRefusal(() -> bazaar.checkIn(saraTicket)); // the ticket was already used
        System.out.println("Attendance: " + bazaar.getAttendanceCount()
                + " of " + bazaar.getRegistrations().size());
        bazaar.nextState();

        firstAid.recordHours(6);
        VolunteerCertificate certificate = new VolunteerCertificate(1, sara);
        sara.addCertificate(certificate);
        System.out.println("\n" + certificate.generateCertificate());
    }

    /** Strategy and Adapter: the same call, a different channel. */
    private static void runNotifications() {
        section("5. Notifications (Strategy, Adapter)");
        String message = "Thank you for supporting the Winter Charity Bazaar.";
        facade.sendNotification(donor, message);
        notifications.setStrategy(new SmsStrategy("Masr-SMS-Gateway"));
        facade.sendNotification(donor, message);
        notifications.setStrategy(new SocialMediaAdapter(new ExternalSocialMediaAPI("DEMO-API-KEY"), "Facebook"));
        facade.sendNotification(donor, message);
    }

    /** Iterator: visits the volunteers without knowing how they are stored. */
    private static void runVolunteerList() {
        section("6. Volunteer list (Iterator)");
        VolunteerCollection volunteers = new VolunteerCollection();
        volunteers.addVolunteer(sara);
        volunteers.addVolunteer(youssef);
        Iterator iterator = volunteers.createIterator();
        while (iterator.hasNext()) {
            Volunteer volunteer = iterator.next();
            System.out.println("- " + volunteer.getName() + " | skills: " + volunteer.getSkills()
                    + " | hours: " + volunteer.getTotalHours());
        }
    }

    /** Template Method, plus the admin report behind the proxy. */
    private static void runReports() {
        section("7. Reports (Template Method, Proxy)");
        new ImpactEvaluation(1, "Winter Support", 9, "Blankets delivered", mona).recordEvaluation();
        new ImpactEvaluation(2, "Food Support", 6, "Food parcel still needed", mona).recordEvaluation();

        List<ReportGenerator> reports = new ArrayList<>();
        reports.add(new DonationReportGenerator(donor.getDonationHistory()));
        reports.add(new ImpactReportGenerator(mona.getEvaluations()));
        for (ReportGenerator report : reports) {
            report.generateReport();
        }
        adminView.displaySystemReport("Admin Report");
    }

    // ---------- Helpers ----------

    private static AdminController createAdminController(User user) {
        return new AdminController(new AdminServiceProxy(new RealAdminService(), user));
    }

    private static AdminView createAdminView(Admin user) {
        return new AdminView(user, createAdminController(user));
    }

    /** Runs a request that must be refused and shows the reason. */
    private static void expectRefusal(Runnable request) {
        try {
            request.run();
        } catch (IllegalArgumentException | IllegalStateException refused) {
            System.out.println("Correctly refused: " + refused.getMessage());
            return;
        }
        throw new AssertionError("A request that must be refused was accepted.");
    }

    private static void section(String title) {
        System.out.println("\n==================== " + title + " ====================");
    }
}
