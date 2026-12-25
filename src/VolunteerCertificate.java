import java.util.Date;

/**
 * Task Owner: Kareem Younis - 22P0136
 * Module: Volunteer Management
 * Design Pattern: None (domain class)
 */
public class VolunteerCertificate {
    private int certificateId;
    private Date issueDate;
    private double totalHours;
    private Volunteer volunteer;

    public VolunteerCertificate(int certificateId, Volunteer volunteer) {
        if (volunteer == null) {
            throw new IllegalArgumentException("Certificate needs a volunteer.");
        }
        if (volunteer.getTotalHours() <= 0) {
            throw new IllegalArgumentException(volunteer.getName() + " has no logged hours.");
        }
        this.certificateId = certificateId;
        this.issueDate = new Date();
        this.totalHours = volunteer.getTotalHours();
        this.volunteer = volunteer;
    }

    public String generateCertificate() {
        return "Certificate #" + certificateId + "\n"
                + "Awarded to " + volunteer.getName() + " for " + totalHours + " volunteering hours.\n"
                + "Issued on " + issueDate;
    }

    public int getCertificateId()   { return certificateId; }
    public Date getIssueDate()      { return issueDate; }
    public double getTotalHours()   { return totalHours; }
    public Volunteer getVolunteer() { return volunteer; }
}
