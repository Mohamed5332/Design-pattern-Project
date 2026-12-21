/**
 * Shared Team Class (Event Module — Page 3 of UML Class Diagram).
 * Included here so abstract class User compiles standalone with its exact
 * UML attribute (# registrations : List<EventRegistration>).
 */
public class EventRegistration {
    private int registrationId;
    private String ticketCode;
    private boolean attended;
    private User user;

    public EventRegistration(int registrationId, String ticketCode, User user) {
        this.registrationId = registrationId;
        this.ticketCode = ticketCode;
        this.user = user;
        this.attended = false;
    }

    public String issueTicket() {
        return ticketCode;
    }

    public void markAttendance() {
        this.attended = true;
    }

    public int getRegistrationId() { return registrationId; }
    public String getTicketCode()  { return ticketCode; }
    public boolean isAttended()    { return attended; }
    public User getUser()          { return user; }
}
