/**
 * Task Owner: Mohamed Ghoneem
 * Module: System Integration (Page 2 of UML Class Diagram)
 * Design Pattern: Command Pattern — Command interface
 *
 * Turns a user request (send a notification, add a need, distribute a resource)
 * into an object, so the CommandInvoker can run it, keep a history and undo it.
 */
public interface Command {
    void execute();

    void undo();

    String getDescription();
}
