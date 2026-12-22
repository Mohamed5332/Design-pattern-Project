/**
 * Task Owner: Mohamed Ghoneem
 * Runnable verification & oral discussion demo.
 *
 * Demonstrates all 8 classes owned by Mohamed Ghoneem:
 *   - Facade Pattern : NonProfitFacade
 *   - Command Pattern: Command, SendNotificationCommand, AddNeedCommand,
 *                      DistributeResourceCommand, CommandInvoker
 *   - MVC (User side): UserController, UserView
 * and shows the facade wiring the teammates' modules together.
 */
public class MohamedGhoneemDemo {

    public static void main(String[] args) {
        // MVC wiring: Model is reached through the Facade, the View only prints,
        // the Controller turns user actions into Commands.
        NonProfitFacade facade = new NonProfitFacade();
        UserView view = new UserView();
        UserController controller = new UserController(facade, view, new CommandInvoker());

        view.showHeader("1. Register users (Facade -> User / Beneficiary + DB)");
        controller.registerBeneficiary(301, "Mona Hassan", "mona.hassan@example.com", "+201012345678", "14 El-Tahrir St, Cairo");
        controller.registerBeneficiary(302, "Tarek Mahmoud", "tarek.m@example.com", "+201198765432", "8 El-Horreya Rd, Giza");
        controller.registerBeneficiary(301, "Duplicate", "x@example.com", "", "");

        view.showHeader("2. Commands: add needs");
        controller.addNeed(301, "Monthly Food Parcel");
        controller.addNeed(301, "School Supplies");
        controller.addNeed(302, "Winter Blankets");

        view.showHeader("3. Command: distribute a resource (Facade -> ResourceDistribution)");
        controller.distributeResource(301, "Monthly Food Parcel", 2);
        controller.showProfile(301);

        view.showHeader("4. Undo the distribution, then redo it");
        controller.undo();
        controller.showProfile(301);
        controller.redo();

        view.showHeader("5. Command: notifications on 3 channels (Facade -> Strategy / Adapter)");
        controller.sendNotification(301, "Your food parcel is ready for pickup.", NonProfitFacade.CHANNEL_SMS);
        controller.sendNotification(302, "Winter blankets arrive next week.", NonProfitFacade.CHANNEL_EMAIL);
        controller.sendNotification(301, "Thanks to our donors, 50 families got food parcels this month!", NonProfitFacade.CHANNEL_SOCIAL);
        controller.sendNotification(301, "Test", "fax");

        view.showHeader("6. Undo the last notification (sends a correction)");
        controller.undo();

        view.showHeader("7. Events and impact (Facade -> EventRegistration / ImpactEvaluation)");
        controller.registerForEvent(302, "Winter Charity Bazaar");
        controller.evaluateImpact(301, "Family Nutrition Program", 9, "Nutrition improved");

        view.showHeader("8. Broadcast to everyone");
        controller.broadcast("The support center is open tomorrow 9 AM - 4 PM.", NonProfitFacade.CHANNEL_SMS);

        view.showHeader("9. Final state");
        controller.showAllUsers();
        controller.showHistory();
    }
}
