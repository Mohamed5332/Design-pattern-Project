import java.util.Arrays;

/**
 * Task Owner: Zakaria Alaa Eisa
 * Runnable verification & oral discussion demo.
 *
 * Demonstrates the 8 classes owned by Zakaria Alaa Eisa (Page 3 of UML Class Diagram):
 *   - State Pattern   : Event (context), EventState, PlannedState, OngoingState, CompletedState
 *   - Observer Pattern: Subject, Observer (Event is the subject, User is the observer)
 *   - Event Management: Event, EventRegistration (ticketing & attendance)
 */
public class ZakariaEisaDemo {

    public static void main(String[] args) {
        MainController controller = new MainController(new NonProfitFacade());

        Donor ahmed = new Donor(101, "Ahmed Ali", "ahmed@example.com", "+201000000001", "Individual");
        Volunteer sara = new Volunteer(201, "Sara Nabil", "sara@example.com", "+201000000002",
                Arrays.asList("First Aid"), "Weekends");
        Beneficiary mona = new Beneficiary(301, "Mona Hassan", "mona@example.com", "+201012345678", "Cairo");

        Event workshop = new Event(1, "First Aid Workshop", "Workshop", "Ain Shams University", 2);
        workshop.addTask(new VolunteerTask(11, "First Aid Desk", "First Aid", workshop));

        section("1. Planned: registration is open until the event is full");
        printStatus(workshop);
        controller.handleEventRegistration(ahmed, workshop);
        controller.handleEventRegistration(ahmed, workshop);
        controller.handleEventRegistration(sara, workshop);
        controller.handleEventRegistration(mona, workshop);
        String ahmedTicket = workshop.getRegistrations().get(0).issueTicket();
        attempt(() -> workshop.checkIn(ahmedTicket));
        printStatus(workshop);

        section("2. Observer: every registered user is notified");
        workshop.updateEvent("the workshop moved to Hall B.");
        workshop.sendReminders();

        section("3. Observer: a detached user is no longer notified");
        workshop.detach(sara);
        workshop.updateEvent("please arrive 15 minutes early.");
        workshop.attach(sara);

        section("4. Ongoing: registration is closed, attendance is open");
        workshop.nextState();
        controller.handleEventRegistration(mona, workshop);
        workshop.checkIn(ahmedTicket);
        attempt(() -> workshop.checkIn(ahmedTicket));
        attempt(() -> workshop.checkIn("TCK-0000"));
        printStatus(workshop);

        section("5. Completed: nothing can change any more");
        workshop.nextState();
        String saraTicket = workshop.getRegistrations().get(1).issueTicket();
        attempt(() -> workshop.checkIn(saraTicket));
        controller.handleEventRegistration(mona, workshop);
        attempt(workshop::nextState);
        printStatus(workshop);
    }

    private static void attempt(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("[Rejected] " + e.getMessage());
        }
    }

    private static void printStatus(Event event) {
        System.out.println(">> " + event.getTitle() + " | State: " + event.getState()
                + " | Registered: " + event.getRegistrations().size() + "/" + event.getCapacity()
                + " | Attended: " + event.getAttendanceCount()
                + " | Tasks: " + event.getTasks().size());
    }

    private static void section(String title) {
        System.out.println("\n==================== " + title + " ====================");
    }
}
