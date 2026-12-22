import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Task Owner: Mohamed Ghoneem
 * Module: Command Execution (Page 2 of UML Class Diagram)
 * Design Pattern: Command Pattern — Invoker
 *
 * Runs commands without knowing what they do and keeps them in a history
 * (ActionInvoker 1 <>-- 0..* Command : stores history) so the last one can be undone.
 */
public class ActionInvoker {
    private List<Command> history;

    public ActionInvoker() {
        this.history = new ArrayList<>();
    }

    public void executeCommand(Command cmd) {
        if (cmd == null) {
            throw new IllegalArgumentException("Command cannot be null.");
        }
        cmd.execute();
        history.add(cmd);
    }

    public void undoLastCommand() {
        if (history.isEmpty()) {
            System.out.println("[ActionInvoker] Nothing to undo.");
            return;
        }
        history.remove(history.size() - 1).undo();
    }

    public List<Command> getHistory() {
        return Collections.unmodifiableList(history);
    }
}
