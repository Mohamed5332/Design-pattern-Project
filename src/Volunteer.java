import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Task Owner: Kareem Younis - 22P0136
 * Module: Volunteer Management
 * Design Pattern: Iterator (element of VolunteerCollection)
 */
public class Volunteer extends User {
    private List<String> skills;
    private String availability;
    private double totalHours;
    private List<VolunteerTask> assignedTasks;
    private List<VolunteerCertificate> certificates;

    public Volunteer(int userId, String name, String email, String phone, List<String> skills, String availability) {
        super(userId, name, email, phone, "Volunteer");
        this.skills = (skills != null) ? new ArrayList<>(skills) : new ArrayList<>();
        this.availability = availability;
        this.assignedTasks = new ArrayList<>();
        this.certificates = new ArrayList<>();
    }

    public void logHours(double hours) {
        if (hours <= 0) {
            throw new IllegalArgumentException("Hours must be greater than zero.");
        }
        totalHours += hours;
    }

    public void addCertificate(VolunteerCertificate certificate) {
        if (certificate == null || certificate.getVolunteer() != this) {
            throw new IllegalArgumentException("Certificate does not belong to this volunteer.");
        }
        if (!certificates.contains(certificate)) {
            certificates.add(certificate);
        }
    }

    void addTask(VolunteerTask task) {
        if (!assignedTasks.contains(task)) {
            assignedTasks.add(task);
        }
    }

    void removeTask(VolunteerTask task) {
        assignedTasks.remove(task);
    }

    public List<VolunteerCertificate> getCertificates() { return Collections.unmodifiableList(certificates); }
    public List<String> getSkills()               { return Collections.unmodifiableList(skills); }
    public String getAvailability()               { return availability; }
    public double getTotalHours()                 { return totalHours; }
    public List<VolunteerTask> getAssignedTasks() { return Collections.unmodifiableList(assignedTasks); }
}
