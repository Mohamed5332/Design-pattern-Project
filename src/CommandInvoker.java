import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Task Owner: Mohamed Ghoneem
 * Module: System Integration (Page 2 of UML Class Diagram)
 * Design Pattern: Command Pattern — Invoker
 *
 * Runs commands without knowing what they do, and keeps a history stack so the
 * last action can be undone (and redone).
 */
public class CommandInvoker {
    private final Deque<Command> history = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();

    public void executeCommand(Command command) {
        if (command == null) {
            throw new IllegalArgumentException("Command cannot be null.");
        }
        command.execute();
        history.push(command);
        redoStack.clear();
    }

    /** @return the undone command, or null if there is nothing to undo */
    public Command undoLast() {
        if (history.isEmpty()) {
            return null;
        }
        Command command = history.pop();
        command.undo();
        redoStack.push(command);
        return command;
    }

    /** @return the redone command, or null if there is nothing to redo */
    public Command redoLast() {
        if (redoStack.isEmpty()) {
            return null;
        }
        Command command = redoStack.pop();
        command.execute();
        history.push(command);
        return command;
    }

    /** Most recent command first. */
    public List<String> getHistory() {
        List<String> descriptions = new ArrayList<>();
        for (Command command : history) {
            descriptions.add(command.getDescription());
        }
        return descriptions;
    }
}
