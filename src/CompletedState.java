/**
 * Task Owner: Zakaria Alaa Eisa
 * Module: Event Management (Page 3 of UML Class Diagram)
 * Design Pattern: State Pattern — Concrete State
 *
 * The event is over: nothing can change any more and there is no next state.
 */
public class CompletedState implements EventState {

    @Override
    public void handleRegistration(Event ev) {
        throw new IllegalStateException("Event \"" + ev.getTitle() + "\" is completed, registration is closed.");
    }

    @Override
    public void handleAttendance(Event ev) {
        throw new IllegalStateException("Event \"" + ev.getTitle() + "\" is completed, attendance is closed.");
    }

    @Override
    public void nextState(Event ev) {
        throw new IllegalStateException("Event \"" + ev.getTitle() + "\" is completed, there is no next state.");
    }

    @Override
    public String toString() {
        return "Completed";
    }
}
