/**
 * Author: Mahmoud Nashaat - 22P0126
 * Module: Donation Management
 * Design Pattern: Decorator Pattern (Concrete Decorator)
 */
public class ThankYouDecorator extends ReceiptDecorator {
    private String customMessage;

    public ThankYouDecorator(Receipt wrapped, String customMessage) {
        super(wrapped);
        if (customMessage == null || customMessage.isBlank()) {
            throw new IllegalArgumentException("Custom message cannot be null or blank.");
        }
        this.customMessage = customMessage.trim();
    }

    @Override
    public String generateContent() {
        return super.generateContent()
                + "\n--- Note ---\n"
                + customMessage;
    }

    public String getCustomMessage() { return customMessage; }
}
