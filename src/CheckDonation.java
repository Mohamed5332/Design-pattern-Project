import java.util.Locale;

/**
 * Author: Mahmoud Nashaat - 22P0126
 * Module: Donation Management
 * Design Patterns: Factory Method (Concrete Product), Decorator Pattern (Receipt Integration)
 */
public class CheckDonation extends Donation {
    private String checkNumber;
    private String bankName;

    public CheckDonation(int donationId, double amount, Donor donor, String checkNumber, String bankName) {
        super(donationId, amount, "Check", donor);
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
    public void processDonation() {
        System.out.println("[CHECK DONATION] Processed check #" + checkNumber + " from " + bankName
                + " for $" + String.format(Locale.ROOT, "%.2f", amount));
        generateStandardReceipt();
    }

    public String getCheckNumber() { return checkNumber; }
    public String getBankName()    { return bankName; }
}
