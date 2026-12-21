/**
 * Task Owner: Mohamed Magdy
 * Module: Communication Module (Page 3 of UML Class Diagram)
 * Design Pattern: Strategy Pattern — Concrete Strategy (SMS)
 *
 * Sends concise SMS notifications to a recipient's mobile phone via an SMS gateway.
 */
public class SmsStrategy implements CommunicationStrategy {
    private String smsGateway;

    public SmsStrategy(String smsGateway) {
        if (smsGateway == null || smsGateway.trim().isEmpty()) {
            throw new IllegalArgumentException("SMS gateway name cannot be null or empty.");
        }
        this.smsGateway = smsGateway.trim();
    }

    @Override
    public void send(User user, String msg) {
        if (user == null) {
            throw new IllegalArgumentException("Recipient user cannot be null.");
        }
        if (msg == null || msg.trim().isEmpty()) {
            throw new IllegalArgumentException("SMS message content cannot be empty.");
        }
        if (user.getPhone() == null || user.getPhone().isEmpty()) {
            System.out.println("[SMS WARNING] Cannot send SMS to " + user.getName()
                    + ": no phone number on file.");
            return;
        }

        String cleanMsg = msg.trim();
        int segments = (int) Math.ceil(cleanMsg.length() / 160.0);

        System.out.println("--------------------------------------------------");
        System.out.println("[SMS SENT via Gateway: " + smsGateway + "]");
        System.out.println("  To Phone : " + user.getPhone() + " (" + user.getName() + ")");
        System.out.println("  Segments : " + segments + " SMS (" + cleanMsg.length() + " chars)");
        System.out.println("  Text     : " + cleanMsg);
        System.out.println("--------------------------------------------------");
    }

    public String getSmsGateway() {
        return smsGateway;
    }

    public void setSmsGateway(String smsGateway) {
        if (smsGateway == null || smsGateway.trim().isEmpty()) {
            throw new IllegalArgumentException("SMS gateway name cannot be null or empty.");
        }
        this.smsGateway = smsGateway.trim();
    }
}
