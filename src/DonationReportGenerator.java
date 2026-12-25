import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Task Owner: Kareem Younis - 22P0136
 * Module: Reporting
 * Design Pattern: Template Method (Concrete Class)
 */
public class DonationReportGenerator extends ReportGenerator {
    private List<Donation> source;
    private List<Donation> data;
    private double total;

    public DonationReportGenerator(List<Donation> donations) {
        if (donations == null) {
            throw new IllegalArgumentException("Donation list cannot be null.");
        }
        this.source = donations;
    }

    @Override
    protected void fetchData() {
        data = new ArrayList<>(source);
        total = 0;
        for (Donation donation : data) {
            total += donation.getAmount();
        }
    }

    @Override
    protected String formatContent() {
        StringBuilder report = new StringBuilder("=== Donation Report ===\n");
        report.append("Number of donations: ").append(data.size()).append('\n');
        report.append("Total: $").append(String.format(Locale.ROOT, "%.2f", total)).append('\n');
        for (Donation donation : data) {
            report.append("- ").append(donation.getDetails()).append('\n');
        }
        return report.toString();
    }
}
