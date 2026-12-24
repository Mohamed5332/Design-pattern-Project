/**
 * Author: Mahmoud Nashaat - 22P0126
 * Module: Donation Management
 * Design Pattern: Factory Method
 */
public class InKindDonationFactory extends DonationFactory {
    private String itemDescription;

    public InKindDonationFactory(String itemDescription) {
        if (itemDescription == null || itemDescription.isBlank()) {
            throw new IllegalArgumentException("Item description cannot be null or blank.");
        }
        this.itemDescription = itemDescription.trim();
    }

    @Override
    public Donation createDonation(double amt, Donor donor) {
        validateCreationArgs(amt, donor);
        return new InKindDonation(generateDonationId(), amt, donor, itemDescription);
    }

    public String getItemDescription() { return itemDescription; }
}
