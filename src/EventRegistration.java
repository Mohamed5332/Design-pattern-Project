/**
 * Task Owner: Zakaria Alaa Eisa
 * Module: Registration & Notifications (Page 3 of UML Class Diagram)
 *
 * One user's place at one event: holds the ticket and the attendance flag
 * (Event 1 <*>-- 0..* EventRegistration, User 1 -- 0..* EventRegistration).
 */
public class EventRegistration {
    private int registrationId;
    private String ticketCode;
    private boolean attended;
    private Event event;
    private User user;

    public EventRegistration(int registrationId, String ticketCode, User user) {
        if (user == null) {
            throw new IllegalArgumentException("Registration must have a user.");
        }
        this.registrationId = registrationId;
        this.ticketCode = ticketCode;
        this.user = user;
        this.attended = false;
    }

    /** Returns the ticket code, generating one if none was supplied. */
    public String issueTicket() {
        if (ticketCode == null || ticketCode.trim().isEmpty()) {
            ticketCode = "TCK-" + registrationId;
        }
        return ticketCode;
    }

    /** Checks the user in. The event's current state decides whether this is allowed. */
    public void markAttendance() {
        if (event == null) {
            throw new IllegalStateException("Ticket " + issueTicket() + " does not belong to an event.");
        }
        event.getState().handleAttendance(event);
        if (attended) {
            throw new IllegalStateException("Ticket " + issueTicket() + " was already used.");
        }
        attended = true;
        DatabaseConnection.getInstance().executeQuery(
                "UPDATE event_registrations SET attended = TRUE WHERE id = " + registrationId);
    }

    /** Called by Event when the registration is added to it or removed from it. */
    void setEvent(Event event) {
        this.event = event;
    }

    public int getRegistrationId() { return registrationId; }
    public String getTicketCode()  { return ticketCode; }
    public boolean isAttended()    { return attended; }
    public Event getEvent()        { return event; }
    public User getUser()          { return user; }
}
