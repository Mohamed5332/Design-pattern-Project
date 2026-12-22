/**
 * Task Owner: Zakaria Alaa Eisa
 * Module: Event Management (Page 3 of UML Class Diagram)
 * Design Pattern: State Pattern — State
 *
 * Each stage of an event's life is its own class that decides what is allowed
 * at that stage, so Event needs no if/else on a status field:
 *
 *   PlannedState --nextState--> OngoingState --nextState--> CompletedState
 *
 * handleRegistration and handleAttendance return normally when the action is
 * allowed and throw IllegalStateException with the reason when it is not.
 */
public interface EventState {
    void handleRegistration(Event ev);

    void handleAttendance(Event ev);

    void nextState(Event ev);
}
