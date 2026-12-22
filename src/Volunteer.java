import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Shared Team Class (User Hierarchy — Page 1 & Page 4 of UML Class Diagram).
 * Placeholder so the Command/Facade layer compiles and runs; replace with the
 * Volunteer module owner's version (with certificates and Iterator).
 */
public class Volunteer extends User {
    private List<String> skills;
    private String availability;
    private double totalHours;
    private List<VolunteerTask> assignedTasks;

    public Volunteer(int userId, String name, String email, String phone, List<String> skills, String availability) {
        super(userId, name, email, phone, "Volunteer");
        this.skills = (skills != null) ? new ArrayList<>(skills) : new ArrayList<>();
        this.availability = availability;
        this.assignedTasks = new ArrayList<>();
    }

    public void logHours(double hours) {
        if (hours <= 0) {
            throw new IllegalArgumentException("Hours must be greater than zero.");
        }
        totalHours += hours;
    }

    void addTask(VolunteerTask task) {
        if (!assignedTasks.contains(task)) {
            assignedTasks.add(task);
        }
    }

    void removeTask(VolunteerTask task) {
        assignedTasks.remove(task);
    }

    public List<String> getSkills()               { return Collections.unmodifiableList(skills); }
    public String getAvailability()               { return availability; }
    public double getTotalHours()                 { return totalHours; }
    public List<VolunteerTask> getAssignedTasks() { return Collections.unmodifiableList(assignedTasks); }
}
