import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Author: Mahmoud Nashaat - 22P0126
 * Module: Donation Management
 * Design Patterns: Factory Method (Product), Decorator Pattern (Receipt Association), Observer Pattern (Subject)
 */
public abstract class Donation implements Subject {
    protected int donationId;
    protected double amount;
    protected Date date;
    protected String donationType;
    protected Donor donor;
    protected List<Observer> observers;
    protected Receipt receipt;

    protected Donation(int donationId, double amount, String donationType, Donor donor) {
        if (donationId <= 0) {
            throw new IllegalArgumentException("Donation ID must be greater than zero.");
        }
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Donation amount must be a finite number greater than zero.");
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
        this.receipt = null;
    }

    public abstract void processDonation();

    /**
     * Builds and stores the decorated receipt for this donation if not already generated.
     *
     * Simulation assumptions (academic demonstration only; not real-world tax advice or calculation):
     * - Uses donationId as receiptId.
     * - Uses a fictional demonstration tax ID ("DEMO-TAX-ID-0000").
     * - Uses the donation amount as the demonstration deductible amount.
     */
    protected void generateStandardReceipt() {
        if (this.receipt == null) {
            String demoTaxId = "DEMO-TAX-ID-0000";
            Receipt r = new ThankYouDecorator(
                    new TaxDocumentDecorator(
                            new BasicReceipt(donationId, amount),
                            demoTaxId,
                            amount
                    ),
                    "Thank you for your support!"
            );
            this.receipt = r;
        }
    }

    public String getDetails() {
        return donationType + " donation #" + donationId + " of $" + String.format(Locale.ROOT, "%.2f", amount) + " by " + donor.getName();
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
        for (Observer o : new ArrayList<>(observers)) {
            o.update(msg);
        }
    }

    public int getDonationId()  { return donationId; }
    public double getAmount()   { return amount; }
    public Donor getDonor()     { return donor; }
    public Receipt getReceipt() { return receipt; }
}
