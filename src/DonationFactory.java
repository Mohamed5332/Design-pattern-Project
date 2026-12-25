/**
 * Author: Mahmoud Nashaat - 22P0126
 * Module: Donation Management
 * Design Pattern: Factory Method
 */
public abstract class DonationFactory {
    private static int nextId = -1;

    public abstract Donation createDonation(double amt, Donor donor);

    protected static synchronized int generateDonationId() {
        if (nextId < 0) {
            nextId = DatabaseConnection.getInstance().getNextId("donations", "id", 2001);
        }
        return nextId++;
    }

    protected static void validateCreationArgs(double amt, Donor donor) {
        if (Double.isNaN(amt) || Double.isInfinite(amt) || amt <= 0) {
            throw new IllegalArgumentException("Donation amount must be a finite number greater than zero.");
        }
        if (donor == null) {
            throw new IllegalArgumentException("Donation must have a donor.");
        }
    }
}
