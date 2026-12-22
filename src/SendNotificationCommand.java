/**
 * Task Owner: Mohamed Ghoneem
 * Module: System Integration (Page 2 of UML Class Diagram)
 * Design Pattern: Command Pattern — Concrete Command (Receiver: NonProfitFacade)
 *
 * Sends a message to one user on a chosen channel. A sent message cannot be
 * recalled, so undo() sends a correction on the same channel.
 */
public class SendNotificationCommand implements Command {
    private final NonProfitFacade facade;
    private final int userId;
    private final String message;
    private final String channel;

    public SendNotificationCommand(NonProfitFacade facade, int userId, String message, String channel) {
        if (facade == null) {
            throw new IllegalArgumentException("Facade cannot be null.");
        }
        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException("Message cannot be empty.");
        }
        this.facade = facade;
        this.userId = userId;
        this.message = message.trim();
        this.channel = channel;
    }

    @Override
    public void execute() {
        facade.sendNotification(userId, message, channel);
    }

    @Override
    public void undo() {
        facade.sendNotification(userId, "Correction: please disregard our previous message (\"" + message + "\").", channel);
    }

    @Override
    public String getDescription() {
        return "Send " + channel + " to user #" + userId;
    }
}
