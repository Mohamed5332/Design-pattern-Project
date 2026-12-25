import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Task Owner: Kareem Younis - 22P0136
 * Module: Reporting
 * Design Pattern: Template Method (Concrete Class)
 */
public class ImpactReportGenerator extends ReportGenerator {
    private List<ImpactEvaluation> source;
    private List<ImpactEvaluation> data;
    private double average;

    public ImpactReportGenerator(List<ImpactEvaluation> evaluations) {
        if (evaluations == null) {
            throw new IllegalArgumentException("Evaluation list cannot be null.");
        }
        this.source = evaluations;
    }

    @Override
    protected void fetchData() {
        data = new ArrayList<>(source);
        double sum = 0;
        for (ImpactEvaluation evaluation : data) {
            sum += evaluation.getImpactScore();
        }
        average = data.isEmpty() ? 0 : sum / data.size();
    }

    @Override
    protected String formatContent() {
        StringBuilder report = new StringBuilder("=== Impact Report ===\n");
        for (ImpactEvaluation evaluation : data) {
            report.append("- ").append(evaluation.calculateImpact()).append('\n');
        }
        report.append("Average score: ").append(String.format(Locale.ROOT, "%.1f", average)).append("/10\n");
        return report.toString();
    }
}
