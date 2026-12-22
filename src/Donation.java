import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Shared Team Class (Donation Module — Page 2 of UML Class Diagram).
 * Placeholder so the Command/Facade layer compiles and runs; replace with the
 * Donation module owner's full version (with Receipt / Decorator).
 */
public abstract class Donation implements Subject {
    protected int donationId;
    protected double amount;
    protected Date date;
    protected String donationType;
    protected Donor donor;
    protected List<Observer> observers;

    protected Donation(int donationId, double amount, String donationType, Donor donor) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Donation amount must be greater than zero.");
        }
        if (donor == null) {
            throw new IllegalArgumentException("Donation must have a donor.");
        }
        this.donationId = donationId;
        this.amount = amount;
        this.date = new Date();
        this.donationType = donationType;
        this.donor = donor;
        this.observers = new ArrayList<>();
    }

    public abstract void processDonation();

    public String getDetails() {
        return donationType + " donation #" + donationId + " of $" + String.format("%.2f", amount) + " by " + donor.getName();
    }

    @Override
    public void attach(Observer o) {
        if (o != null && !observers.contains(o)) {
            observers.add(o);
        }
    }

    @Override
    public void detach(Observer o) {
        observers.remove(o);
    }

    @Override
    public void notifyObservers(String msg) {
        for (Observer o : observers) {
            o.update(msg);
        }
    }

    public int getDonationId()  { return donationId; }
    public double getAmount()   { return amount; }
    public Donor getDonor()     { return donor; }
}
