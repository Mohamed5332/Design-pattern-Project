import java.util.List;

/**
 * Task Owner: Mohamed Magdy
 * Module: Communication Module (Page 3 of UML Class Diagram)
 * Design Pattern: Strategy Pattern — Context
 *
 * Maintains a reference to a CommunicationStrategy and allows switching between
 * EmailStrategy, SmsStrategy, and SocialMediaAdapter dynamically at runtime.
 */
public class NotificationService {
    // Directed Association (1 --> 1 uses) shown in Page 3 of UML Class Diagram
    private CommunicationStrategy strategy;

    public NotificationService() {
    }

    public NotificationService(CommunicationStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(CommunicationStrategy s) {
        if (s == null) {
            throw new IllegalArgumentException("CommunicationStrategy cannot be null.");
        }
        this.strategy = s;
    }

    public CommunicationStrategy getStrategy() {
        return strategy;
    }

    public void sendNotification(User user, String msg) {
        if (strategy == null) {
            throw new IllegalStateException(
                    "No CommunicationStrategy configured. Call setStrategy() before sending.");
        }
        strategy.send(user, msg);
    }

    /**
     * Convenience method to broadcast an announcement or outreach message to a list
     * of recipients (Donors, Volunteers, or Beneficiaries) using the active strategy.
     */
    public void broadcastNotification(List<? extends User> recipients, String msg) {
        if (strategy == null) {
            throw new IllegalStateException(
                    "No CommunicationStrategy configured. Call setStrategy() before broadcasting.");
        }
        if (recipients == null || recipients.isEmpty()) {
            return;
        }
        for (User recipient : recipients) {
            strategy.send(recipient, msg);
        }
    }
}
