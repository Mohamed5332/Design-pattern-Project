/**
 * Shared Team Class (Donation Module — Page 2 of UML Class Diagram).
 * Placeholder so the Command/Facade layer compiles and runs; replace with the Donation module owner's version.
 */
public class OnlineDonation extends Donation {
    private String transactionId;
    private String paymentGateway;

    public OnlineDonation(int donationId, double amount, Donor donor, String paymentGateway) {
        super(donationId, amount, "Online", donor);
        this.paymentGateway = paymentGateway;
        this.transactionId = "TXN-" + donationId;
    }

    @Override
    public void processDonation() {
        System.out.println("[ONLINE DONATION] Charged $" + String.format("%.2f", amount) + " via " + paymentGateway
                + " (" + transactionId + ")");
    }

    public String getTransactionId()  { return transactionId; }
    public String getPaymentGateway() { return paymentGateway; }
}
