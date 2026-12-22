import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Shared Team Class (User Hierarchy — Page 1 of UML Class Diagram).
 * Placeholder so the Command/Facade layer compiles and runs; replace with the owner's version.
 */
public class Donor extends User {
    private String donorType;
    private double totalDonated;
    private List<Donation> donations;

    public Donor(int userId, String name, String email, String phone, String donorType) {
        super(userId, name, email, phone, "Donor");
        this.donorType = donorType;
        this.donations = new ArrayList<>();
    }

    public List<Donation> getDonationHistory() {
        return Collections.unmodifiableList(donations);
    }

    public void addDonation(Donation donation) {
        if (donation != null && !donations.contains(donation)) {
            donations.add(donation);
            totalDonated += donation.getAmount();
        }
    }

    public void removeDonation(Donation donation) {
        if (donations.remove(donation)) {
            totalDonated -= donation.getAmount();
        }
    }

    public String getDonorType()    { return donorType; }
    public double getTotalDonated() { return totalDonated; }
}
