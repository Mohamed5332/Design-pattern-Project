/**
 * Task Owner: Mohamed Ghoneem
 * Module: Command Execution (Page 2 of UML Class Diagram)
 * Design Pattern: Command Pattern — Concrete Command (Receiver: VolunteerTask)
 *
 * Assigns a volunteer to a task. It remembers who was assigned before, so
 * undo() restores exactly the previous state.
 */
public class AssignVolunteerCommand implements Command {
    private Volunteer volunteer;
    private VolunteerTask task;
    private Volunteer previousVolunteer;

    public AssignVolunteerCommand(Volunteer volunteer, VolunteerTask task) {
        if (volunteer == null || task == null) {
            throw new IllegalArgumentException("Volunteer and task are required.");
        }
        this.volunteer = volunteer;
        this.task = task;
    }

    @Override
    public void execute() {
        previousVolunteer = task.getAssignedVolunteer();
        task.assignVolunteer(volunteer);
        volunteer.update("You were assigned to task \"" + task.getTitle() + "\".");
    }

    @Override
    public void undo() {
        task.assignVolunteer(previousVolunteer);
        volunteer.update("Your assignment to task \"" + task.getTitle() + "\" was cancelled.");
    }
}
