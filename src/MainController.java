/**
 * Task Owner: Mohamed Ghoneem
 * Module: Presentation & Control (Page 1 of UML Class Diagram)
 * Design Pattern: MVC — Controller
 *
 * Receives requests from UserView, validates them and forwards them to the
 * NonProfitFacade (MainController 1 --> 1 NonProfitFacade : calls).
 * It never touches the subsystems directly.
 */
public class MainController {
    private NonProfitFacade facade;

    public MainController(NonProfitFacade facade) {
        if (facade == null) {
            throw new IllegalArgumentException("Facade cannot be null.");
        }
        this.facade = facade;
    }

    public void handleDonation(Donor donor, DonationFactory factory, double amt) {
        if (amt <= 0) {
            reject("Donation amount must be greater than zero.");
            return;
        }
        run(() -> facade.processDonation(donor, factory, amt));
    }

    public void handleEventRegistration(User user, Event ev) {
        run(() -> facade.registerForEvent(user, ev));
    }

    public void handleVolunteerAssign(Volunteer vol, VolunteerTask task) {
        run(() -> facade.assignVolunteerToTask(vol, task));
    }

    public void handleUndo() {
        run(facade::undoLastAction);
    }

    private void run(Runnable request) {
        try {
            request.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            reject(e.getMessage());
        }
    }

    private void reject(String reason) {
        System.out.println("[MainController] Request rejected: " + reason);
    }
}
