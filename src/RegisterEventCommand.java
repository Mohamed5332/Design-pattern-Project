/**
 * Task Owner: Mohamed Ghoneem
 * Module: Command Execution (Page 2 of UML Class Diagram)
 * Design Pattern: Command Pattern — Concrete Command (Receiver: Event)
 *
 * Registers a user for an event: issues a ticket, links the registration to the
 * user and the event, and subscribes the user (Observer) to event updates.
 * undo() cancels the registration.
 */
public class RegisterEventCommand implements Command {
    private static int nextRegistrationId = -1;

    private User user;
    private Event event;
    private EventRegistration registration;

    public RegisterEventCommand(User user, Event event) {
        if (user == null || event == null) {
            throw new IllegalArgumentException("User and event are required.");
        }
        this.user = user;
        this.event = event;
    }

    private static synchronized int allocateRegistrationId() {
        if (nextRegistrationId < 0) {
            nextRegistrationId = DatabaseConnection.getInstance().getNextId("event_registrations", "id", 7001);
        }
        return nextRegistrationId++;
    }

    @Override
    public void execute() {
        int id = allocateRegistrationId();
        EventRegistration created = new EventRegistration(id, "TCK-" + id, user);
        event.addRegistration(created);
        registration = created;
        user.addRegistration(registration);
        event.attach(user);
        DatabaseConnection.getInstance().executeQuery("INSERT INTO event_registrations (id, user_id, event_id, ticket) VALUES ("
                + id + ", " + user.getUserId() + ", " + event.getEventId() + ", '" + registration.issueTicket() + "')");
        user.update("You are registered for \"" + event.getTitle() + "\". Ticket: " + registration.issueTicket());
    }

    @Override
    public void undo() {
        if (registration == null) {
            return;
        }
        event.removeRegistration(registration);
        user.removeRegistration(registration);
        event.detach(user);
        DatabaseConnection.getInstance().executeQuery("DELETE FROM event_registrations WHERE id = "
                + registration.getRegistrationId());
        user.update("Your registration for \"" + event.getTitle() + "\" was cancelled.");
        registration = null;
    }
}
