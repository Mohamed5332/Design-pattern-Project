import java.util.Locale;

/**
 * Author: Mahmoud Nashaat - 22P0126
 * Module: Donation Management
 * Design Patterns: Factory Method (Concrete Product), Decorator Pattern (Receipt Integration)
 */
public class InKindDonation extends Donation {
    private String itemDescription;
    private double estimatedValue;

    public InKindDonation(int donationId, double estimatedValue, Donor donor, String itemDescription) {
        super(donationId, estimatedValue, "In-Kind", donor);
        if (itemDescription == null || itemDescription.isBlank()) {
            throw new IllegalArgumentException("Item description cannot be null or blank.");
        }
        this.itemDescription = itemDescription.trim();
        this.estimatedValue = estimatedValue;
    }

    @Override
    public void processDonation() {
        System.out.println("[IN-KIND DONATION] Received \"" + itemDescription
                + "\" with estimated value $" + String.format(Locale.ROOT, "%.2f", estimatedValue));
        generateStandardReceipt();
    }

    public String getItemDescription() { return itemDescription; }
    public double getEstimatedValue()  { return estimatedValue; }
}
