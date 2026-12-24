/**
 * Author: Mahmoud Nashaat - 22P0126
 * Module: Donation Management
 * Design Pattern: Factory Method
 */
public class OnlineDonationFactory extends DonationFactory {
    private String paymentGateway;

    public OnlineDonationFactory() {
        this("PayPal");
    }

    public OnlineDonationFactory(String paymentGateway) {
        if (paymentGateway == null || paymentGateway.isBlank()) {
            throw new IllegalArgumentException("Payment gateway cannot be null or blank.");
        }
        this.paymentGateway = paymentGateway.trim();
    }

    @Override
    public Donation createDonation(double amt, Donor donor) {
        validateCreationArgs(amt, donor);
        return new OnlineDonation(generateDonationId(), amt, donor, paymentGateway);
    }

    public String getPaymentGateway() {
        return paymentGateway;
    }
}
