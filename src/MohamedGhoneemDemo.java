import java.util.Arrays;

/**
 * Task Owner: Mohamed Ghoneem
 * Runnable verification & oral discussion demo.
 *
 * Demonstrates the 8 classes owned by Mohamed Ghoneem (Page 1 & 2 of UML Class Diagram):
 *   - MVC (User side): UserView, MainController
 *   - Facade Pattern : NonProfitFacade
 *   - Command Pattern: ActionInvoker, Command, MakeDonationCommand,
 *                      RegisterEventCommand, AssignVolunteerCommand
 * Flow: UserView -> MainController -> NonProfitFacade -> ActionInvoker -> Command -> subsystem.
 */
public class MohamedGhoneemDemo {

    public static void main(String[] args) {
        NonProfitFacade facade = new NonProfitFacade();
        MainController controller = new MainController(facade);

        Donor ahmed = new Donor(101, "Ahmed Ali", "ahmed@example.com", "+201000000001", "Individual");
        Volunteer sara = new Volunteer(201, "Sara Nabil", "sara@example.com", "+201000000002",
                Arrays.asList("First Aid", "Logistics"), "Weekends");
        Beneficiary mona = new Beneficiary(301, "Mona Hassan", "mona@example.com", "+201012345678", "14 El-Tahrir St, Cairo");
        mona.updateNeeds("Winter Blankets");

        Event bazaar = new Event(1, "Winter Charity Bazaar", "Fundraiser", "Cairo Community Hall", 100);
        VolunteerTask firstAidDesk = new VolunteerTask(11, "First Aid Desk", "First Aid", bazaar);

        UserView donorView = new UserView(ahmed, controller);
        UserView volunteerView = new UserView(sara, controller);

        section("1. Donor makes a donation (MakeDonationCommand)");
        donorView.donate(new OnlineDonationFactory(), 250.0);
        donorView.donate(new OnlineDonationFactory(), -5);
        donorView.displayDashboard();

        section("2. Undo the donation (ActionInvoker.undoLastCommand)");
        donorView.undo();
        donorView.displayDashboard();

        section("3. Register for an event (RegisterEventCommand)");
        donorView.registerFor(bazaar);
        volunteerView.registerFor(bazaar);
        bazaar.sendReminders();

        section("4. Volunteer takes a task (AssignVolunteerCommand)");
        volunteerView.volunteerFor(firstAidDesk);
        volunteerView.displayDashboard();
        donorView.volunteerFor(firstAidDesk);

        section("5. Undo the assignment, then undo the registration");
        volunteerView.undo();
        System.out.println("Task status after undo: " + firstAidDesk.getStatus());
        volunteerView.undo();
        System.out.println("Bazaar registrations: " + bazaar.getRegistrations().size());

        section("6. Facade wires other modules: beneficiary distribution + notification");
        facade.distributeResource(mona, "Winter Blankets", 3);
        facade.sendNotification(ahmed, "Thanks to you, 3 blankets reached a family this week.");

        section("7. Final dashboards");
        donorView.displayDashboard();
        volunteerView.displayDashboard();
        new UserView(mona, controller).displayDashboard();
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("==================== " + title + " ====================");
    }
}
