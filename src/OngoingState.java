/**
 * Task Owner: Zakaria Alaa Eisa
 * Module: Event Management (Page 3 of UML Class Diagram)
 * Design Pattern: State Pattern — Concrete State
 *
 * The event is running: registration is closed and attendance is taken.
 */
public class OngoingState implements EventState {

    @Override
    public void handleRegistration(Event ev) {
        throw new IllegalStateException("Event \"" + ev.getTitle() + "\" has already started, registration is closed.");
    }

    @Override
    public void handleAttendance(Event ev) {
        // Allowed: this is the only state in which attendance is taken.
    }

    @Override
    public void nextState(Event ev) {
        ev.setState(new CompletedState());
    }

    @Override
    public String toString() {
        return "Ongoing";
    }
}
