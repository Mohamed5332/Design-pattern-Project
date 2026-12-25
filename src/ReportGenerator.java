/**
 * Task Owner: Kareem Younis - 22P0136
 * Module: Reporting
 * Design Pattern: Template Method (Abstract Class)
 */
public abstract class ReportGenerator {

    /** The template method: the order of the steps is fixed. */
    public final String generateReport() {
        fetchData();
        String content = formatContent();
        exportReport(content);
        return content;
    }

    protected abstract void fetchData();

    protected abstract String formatContent();

    protected void exportReport(String content) {
        System.out.println(content);
    }
}
