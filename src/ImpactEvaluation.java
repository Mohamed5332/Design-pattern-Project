import java.util.Date;

/**
 * Task Owner: Mohamed Magdy
 * Module: Beneficiary Management (Page 4 of UML Class Diagram)
 *
 * Monitors and evaluates the impact of non-profit programs on a Beneficiary.
 * Consumed by ImpactReportGenerator (Template Method Pattern) during report generation.
 */
public class ImpactEvaluation {
    private int evaluationId;
    private String programName;
    private int impactScore; // Rated 1 to 10
    private String notes;
    private Date date;

    // Bidirectional Association (Beneficiary "1" -- "0..*" ImpactEvaluation : evaluated)
    private Beneficiary beneficiary;
    private boolean recorded;

    public ImpactEvaluation(int evaluationId, String programName, int impactScore,
                            String notes, Beneficiary beneficiary) {
        if (programName == null || programName.trim().isEmpty()) {
            throw new IllegalArgumentException("Program name cannot be null or empty.");
        }
        if (impactScore < 1 || impactScore > 10) {
            throw new IllegalArgumentException("Impact score must be between 1 and 10.");
        }
        if (beneficiary == null) {
            throw new IllegalArgumentException("ImpactEvaluation must be linked to a valid Beneficiary.");
        }

        this.evaluationId = evaluationId;
        this.programName = programName.trim();
        this.impactScore = impactScore;
        this.notes = (notes != null) ? notes.trim() : "";
        this.date = new Date();
        this.beneficiary = beneficiary;
        this.recorded = false;
    }

    /**
     * Links this evaluation to the beneficiary's history and persists it once
     * via the DatabaseConnection Singleton.
     */
    public void recordEvaluation() {
        if (!recorded) {
            beneficiary.addEvaluation(this);
            String sql = "INSERT INTO impact_evaluations (id, beneficiary_id, program_name, score, notes) "
                    + "VALUES (" + evaluationId + ", " + beneficiary.getUserId()
                    + ", '" + programName + "', " + impactScore + ", '" + notes + "')";
            DatabaseConnection.getInstance().executeQuery(sql);
            recorded = true;
        }
    }

    /**
     * Evaluates and classifies the program's effectiveness for this beneficiary
     * based on impactScore (1-10).
     */
    public String calculateImpact() {
        recordEvaluation();
        String impactCategory;
        if (impactScore >= 8) {
            impactCategory = "High Positive Impact (Goals Achieved)";
        } else if (impactScore >= 5) {
            impactCategory = "Moderate Positive Impact (Progressing)";
        } else {
            impactCategory = "Low Impact (Urgent Follow-up Needed)";
        }

        return "Evaluation #" + evaluationId
                + " | Beneficiary: " + beneficiary.getName()
                + " | Program: " + programName
                + " | Score: " + impactScore + "/10 -> " + impactCategory
                + (notes.isEmpty() ? "" : " | Notes: " + notes);
    }

    public int getEvaluationId()        { return evaluationId; }
    public String getProgramName()      { return programName; }
    public int getImpactScore()         { return impactScore; }
    public String getNotes()            { return notes; }
    public Date getDate()               { return date; }
    public Beneficiary getBeneficiary() { return beneficiary; }

    public void setImpactScore(int impactScore) {
        if (impactScore < 1 || impactScore > 10) {
            throw new IllegalArgumentException("Impact score must be between 1 and 10.");
        }
        this.impactScore = impactScore;
    }

    public void setNotes(String notes) {
        this.notes = (notes != null) ? notes.trim() : "";
    }

    @Override
    public String toString() {
        return calculateImpact();
    }
}
