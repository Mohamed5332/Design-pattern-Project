import java.util.Locale;

/**
 * Author: Mahmoud Nashaat - 22P0126
 * Module: Donation Management
 * Design Patterns: Factory Method (Concrete Product), Decorator Pattern (Receipt Integration)
 */
public class OnlineDonation extends Donation {
    private String transactionId;
    private String paymentGateway;

    public OnlineDonation(int donationId, double amount, Donor donor, String paymentGateway) {
        super(donationId, amount, "Online", donor);
        if (paymentGateway == null || paymentGateway.isBlank()) {
            throw new IllegalArgumentException("Payment gateway cannot be null or blank.");
        }
        this.paymentGateway = paymentGateway.trim();
        this.transactionId = "TXN-" + donationId;
    }

    @Override
    public void processDonation() {
        System.out.println("[ONLINE DONATION] Charged $" + String.format(Locale.ROOT, "%.2f", amount) + " via " + paymentGateway
                + " (" + transactionId + ")");
        generateStandardReceipt();
    }

    public String getTransactionId()  { return transactionId; }
    public String getPaymentGateway() { return paymentGateway; }
}
