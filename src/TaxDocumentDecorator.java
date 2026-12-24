import java.util.Locale;

/**
 * Author: Mahmoud Nashaat - 22P0126
 * Module: Donation Management
 * Design Pattern: Decorator Pattern (Concrete Decorator)
 */
public class TaxDocumentDecorator extends ReceiptDecorator {
    private String taxId;
    private double deductibleAmount;

    public TaxDocumentDecorator(Receipt wrapped, String taxId, double deductibleAmount) {
        super(wrapped);
        if (taxId == null || taxId.isBlank()) {
            throw new IllegalArgumentException("Tax ID cannot be null or blank.");
        }
        if (Double.isNaN(deductibleAmount) || Double.isInfinite(deductibleAmount) || deductibleAmount < 0) {
            throw new IllegalArgumentException("Deductible amount must be a finite non-negative number.");
        }
        this.taxId = taxId.trim();
        this.deductibleAmount = deductibleAmount;
    }

    @Override
    public String generateContent() {
        return super.generateContent()
                + "\n--- Tax Document ---\n"
                + "Tax ID            : " + taxId + "\n"
                + "Deductible Amount : $" + String.format(Locale.ROOT, "%.2f", deductibleAmount);
    }

    public String getTaxId()            { return taxId; }
    public double getDeductibleAmount() { return deductibleAmount; }
}
