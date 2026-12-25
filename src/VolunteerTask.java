/**
 * Task Owner: Kareem Younis - 22P0136
 * Module: Volunteer Management
 * Design Pattern: None (receiver of AssignVolunteerCommand)
 */
public class VolunteerTask {
    private int taskId;
    private String title;
    private String requiredSkill;
    private double hoursLogged;
    private String status;
    private Volunteer assignedVolunteer;
    private Event event;

    public VolunteerTask(int taskId, String title, String requiredSkill, Event event) {
        this.taskId = taskId;
        this.title = title;
        this.requiredSkill = requiredSkill;
        this.event = event;
        this.status = "Open";
        if (event != null) {
            event.addTask(this);
        }
    }

    /** Assigns the task; passing null un-assigns it. */
    public void assignVolunteer(Volunteer vol) {
        if (vol != null && requiredSkill != null && !vol.getSkills().contains(requiredSkill)) {
            throw new IllegalArgumentException(vol.getName() + " does not have the required skill '" + requiredSkill + "'.");
        }
        if (assignedVolunteer != null) {
            assignedVolunteer.removeTask(this);
        }
        assignedVolunteer = vol;
        if (vol != null) {
            vol.addTask(this);
            status = "Assigned";
        } else {
            status = "Open";
        }
    }

    public void recordHours(double hours) {
        if (assignedVolunteer == null) {
            throw new IllegalStateException("Task has no assigned volunteer.");
        }
        assignedVolunteer.logHours(hours); // validates before anything changes
        hoursLogged += hours;
    }

    public int getTaskId()                   { return taskId; }
    public String getTitle()                 { return title; }
    public String getRequiredSkill()         { return requiredSkill; }
    public double getHoursLogged()           { return hoursLogged; }
    public String getStatus()                { return status; }
    public Volunteer getAssignedVolunteer()  { return assignedVolunteer; }
    public Event getEvent()                  { return event; }
}
