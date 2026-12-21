/**
 * Task Owner: Mohamed Magdy
 * Module: Communication Module (Page 3 of UML Class Diagram)
 * Design Pattern: Strategy Pattern — Concrete Strategy (Email)
 *
 * Sends formatted email notifications via a configured SMTP server.
 */
public class EmailStrategy implements CommunicationStrategy {
    private String smtpServer;

    public EmailStrategy(String smtpServer) {
        if (smtpServer == null || smtpServer.trim().isEmpty()) {
            throw new IllegalArgumentException("SMTP server address cannot be null or empty.");
        }
        this.smtpServer = smtpServer.trim();
    }

    @Override
    public void send(User user, String msg) {
        if (user == null) {
            throw new IllegalArgumentException("Recipient user cannot be null.");
        }
        if (msg == null || msg.trim().isEmpty()) {
            throw new IllegalArgumentException("Email message content cannot be empty.");
        }
        if (user.getEmail() == null || user.getEmail().isEmpty()) {
            System.out.println("[EMAIL WARNING] Cannot send email to " + user.getName()
                    + ": no email address on file.");
            return;
        }

        System.out.println("--------------------------------------------------");
        System.out.println("[EMAIL SENT via SMTP: " + smtpServer + "]");
        System.out.println("  To      : " + user.getName() + " <" + user.getEmail() + ">");
        System.out.println("  Role    : " + user.getRole());
        System.out.println("  Message : " + msg.trim());
        System.out.println("--------------------------------------------------");
    }

    public String getSmtpServer() {
        return smtpServer;
    }

    public void setSmtpServer(String smtpServer) {
        if (smtpServer == null || smtpServer.trim().isEmpty()) {
            throw new IllegalArgumentException("SMTP server address cannot be null or empty.");
        }
        this.smtpServer = smtpServer.trim();
    }
}
