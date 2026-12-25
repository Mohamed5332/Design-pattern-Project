/**
 * Task Owner: Mohamed Ghoneem
 * Module: Facade, Persistence & Lookup (Page 1 of UML Class Diagram)
 * Design Pattern: Facade Pattern — Facade
 *
 * One simple entry point that connects the whole system. The controller calls
 * one method; the facade talks to the subsystems behind it:
 *   - Donation module     (DonationFactory -> Donation)       via MakeDonationCommand
 *   - Event module        (Event, EventRegistration)          via RegisterEventCommand
 *   - Volunteer module    (Volunteer, VolunteerTask)          via AssignVolunteerCommand
 *   - Beneficiary module  (Beneficiary, ResourceDistribution)
 *   - Communication module (NotificationService + strategies)
 *   - Persistence         (DatabaseConnection Singleton)
 * Undoable actions are dispatched through the ActionInvoker (NonProfitFacade 1 --> 1 ActionInvoker).
 */
public class NonProfitFacade {
    private ActionInvoker invoker;
    private NotificationService notificationService;
    private int nextDistributionId;

    public NonProfitFacade() {
        this(new NotificationService(new EmailStrategy("smtp.nonprofit-org.eg")));
    }

    public NonProfitFacade(NotificationService notificationService) {
        if (notificationService == null) {
            throw new IllegalArgumentException("NotificationService cannot be null.");
        }
        this.invoker = new ActionInvoker();
        this.notificationService = notificationService;
        this.nextDistributionId = DatabaseConnection.getInstance()
                .getNextId("resource_distributions", "id", 1001);
    }

    public void processDonation(Donor donor, DonationFactory factory, double amt) {
        if (donor == null || factory == null) {
            throw new IllegalArgumentException("Donor and donation factory are required.");
        }
        Donation donation = factory.createDonation(amt, donor);
        donation.attach(donor);
        invoker.executeCommand(new MakeDonationCommand(donation));
    }

    public void assignVolunteerToTask(Volunteer vol, VolunteerTask task) {
        invoker.executeCommand(new AssignVolunteerCommand(vol, task));
    }

    public void registerForEvent(User user, Event event) {
        invoker.executeCommand(new RegisterEventCommand(user, event));
    }

    public void distributeResource(Beneficiary ben, String res, int qty) {
        ResourceDistribution distribution = new ResourceDistribution(nextDistributionId++, res, qty, ben);
        distribution.recordDistribution();
        ben.fulfillNeed(res);
        sendNotification(ben, "You received " + qty + "x " + res + ".");
    }

    public void sendNotification(User user, String msg) {
        notificationService.sendNotification(user, msg);
    }

    public void undoLastAction() {
        invoker.undoLastCommand();
    }
}
