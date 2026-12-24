/**
 * Author: Mahmoud Nashaat - 22P0126
 * Module: Donation Management
 * Design Pattern: Factory Method
 */
public class CheckDonationFactory extends DonationFactory {
    private String checkNumber;
    private String bankName;

    public CheckDonationFactory(String checkNumber, String bankName) {
        if (checkNumber == null || checkNumber.isBlank()) {
            throw new IllegalArgumentException("Check number cannot be null or blank.");
        }
        if (bankName == null || bankName.isBlank()) {
            throw new IllegalArgumentException("Bank name cannot be null or blank.");
        }
        this.checkNumber = checkNumber.trim();
        this.bankName = bankName.trim();
    }

    @Override
    public Donation createDonation(double amt, Donor donor) {
        validateCreationArgs(amt, donor);
        return new CheckDonation(generateDonationId(), amt, donor, checkNumber, bankName);
    }

    public String getCheckNumber() { return checkNumber; }
    public String getBankName()    { return bankName; }
}
