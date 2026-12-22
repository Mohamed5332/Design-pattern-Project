/**
 * Task Owner: Mohamed Ghoneem
 * Module: Command Execution (Page 2 of UML Class Diagram)
 * Design Pattern: Command Pattern — Command interface
 *
 * Turns a user request (make a donation, register for an event, assign a
 * volunteer) into an object, so ActionInvoker can run it, store it and undo it.
 */
public interface Command {
    void execute();

    void undo();
}
