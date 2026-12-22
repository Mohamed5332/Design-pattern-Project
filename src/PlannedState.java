/**
 * Task Owner: Zakaria Alaa Eisa
 * Module: Event Management (Page 3 of UML Class Diagram)
 * Design Pattern: State Pattern — Concrete State
 *
 * The event has not started: registration is open while there are free places,
 * attendance cannot be taken yet.
 */
public class PlannedState implements EventState {

    @Override
    public void handleRegistration(Event ev) {
        if (ev.getAvailablePlaces() <= 0) {
            throw new IllegalStateException("Event \"" + ev.getTitle() + "\" is full.");
        }
    }

    @Override
    public void handleAttendance(Event ev) {
        throw new IllegalStateException("Event \"" + ev.getTitle() + "\" has not started yet, attendance cannot be taken.");
    }

    @Override
    public void nextState(Event ev) {
        ev.setState(new OngoingState());
    }

    @Override
    public String toString() {
        return "Planned";
    }
}
