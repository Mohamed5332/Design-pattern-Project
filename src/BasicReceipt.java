import java.util.Date;
import java.util.Locale;

/**
 * Author: Mahmoud Nashaat - 22P0126
 * Module: Donation Management
 * Design Pattern: Decorator Pattern (Concrete Component)
 */
public class BasicReceipt implements Receipt {
    private int receiptId;
    private Date issueDate;
    private double amount;

    public BasicReceipt(int receiptId, double amount) {
        if (receiptId <= 0) {
            throw new IllegalArgumentException("Receipt ID must be greater than zero.");
        }
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Receipt amount must be a finite number greater than zero.");
        }
        this.receiptId = receiptId;
        this.issueDate = new Date();
        this.amount = amount;
    }

    @Override
    public String generateContent() {
        return "=== Donation Receipt ===\n"
                + "Receipt #: " + receiptId + "\n"
                + "Date     : " + issueDate + "\n"
                + "Amount   : $" + String.format(Locale.ROOT, "%.2f", amount);
    }

    public int getReceiptId() { return receiptId; }
    public Date getIssueDate() { return new Date(issueDate.getTime()); }
    public double getAmount() { return amount; }
}
