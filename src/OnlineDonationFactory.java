/**
 * Shared Team Class (Factory Method Pattern — Page 2 of UML Class Diagram).
 * Placeholder so the Command/Facade layer compiles and runs; replace with the Donation module owner's version.
 */
public class OnlineDonationFactory extends DonationFactory {
    private static int nextId = 2001;

    @Override
    public Donation createDonation(double amt, Donor donor) {
        return new OnlineDonation(nextId++, amt, donor, "PayPal");
    }
}
