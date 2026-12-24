import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Author: Mahmoud Nashaat - 22P0126
 * Module: Donation Management
 * Role: Donor Entity
 */
public class Donor extends User {
    private String donorType;
    private double totalDonated;
    private List<Donation> donations;

    public Donor(int userId, String name, String email, String phone, String donorType) {
        super(userId, name, email, phone, "Donor");
        if (donorType == null || donorType.isBlank()) {
            throw new IllegalArgumentException("Donor type cannot be null or blank.");
        }
        this.donorType = donorType.trim();
        this.totalDonated = 0.0;
        this.donations = new ArrayList<>();
    }

    public List<Donation> getDonationHistory() {
        return Collections.unmodifiableList(donations);
    }

    public void addDonation(Donation donation) {
        if (donation == null) {
            throw new IllegalArgumentException("Donation cannot be null.");
        }
        if (donation.getDonor() != this) {
            throw new IllegalArgumentException("Donation belongs to a different donor.");
        }
        for (Donation existing : donations) {
            if (existing == donation) {
                return;
            }
            if (existing.getDonationId() == donation.getDonationId()) {
                throw new IllegalStateException(
                        "A different donation with ID #" + donation.getDonationId() + " already exists in history.");
            }
        }
        donations.add(donation);
        totalDonated += donation.getAmount();
    }

    public void removeDonation(Donation donation) {
        if (donation == null) {
            throw new IllegalArgumentException("Donation cannot be null.");
        }
        if (donations.remove(donation)) {
            recalculateTotal();
        }
    }

    private void recalculateTotal() {
        double sum = 0.0;
        for (Donation donation : donations) {
            sum += donation.getAmount();
        }
        this.totalDonated = sum;
    }

    public String getDonorType()    { return donorType; }
    public double getTotalDonated() { return totalDonated; }
}
