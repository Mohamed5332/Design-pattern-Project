/**
 * Author: Mahmoud Nashaat - 22P0126
 * Module: Donation Management
 * Design Pattern: Decorator Pattern (Abstract Decorator)
 */
public abstract class ReceiptDecorator implements Receipt {
    protected Receipt wrapped;

    public ReceiptDecorator(Receipt wrapped) {
        if (wrapped == null) {
            throw new IllegalArgumentException("Wrapped receipt cannot be null.");
        }
        this.wrapped = wrapped;
    }

    @Override
    public String generateContent() {
        return wrapped.generateContent();
    }
}
