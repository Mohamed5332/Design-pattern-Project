import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Task Owner: Mohamed Magdy
 * Module: Beneficiary Management (Page 1 & Page 4 of UML Class Diagram)
 *
 * Stores beneficiary personal information, address, and needs, and maintains
 * bidirectional associations with ResourceDistribution (1 -- 0..*) and
 * ImpactEvaluation (1 -- 0..*).
 */
public class Beneficiary extends User {
    private List<String> needs;
    private String address;

    // Bidirectional Associations from Page 4 of UML Class Diagram:
    // Beneficiary "1" -- "0..*" ResourceDistribution : receives
    private List<ResourceDistribution> distributions;

    // Beneficiary "1" -- "0..*" ImpactEvaluation : evaluated
    private List<ImpactEvaluation> evaluations;

    public Beneficiary(int userId, String name, String email, String phone, String address) {
        super(userId, name, email, phone, "Beneficiary");
        this.address = (address != null) ? address.trim() : "";
        this.needs = new ArrayList<>();
        this.distributions = new ArrayList<>();
        this.evaluations = new ArrayList<>();
    }

    /**
     * Adds a new need category/item for this beneficiary if not already listed.
     */
    public void updateNeeds(String need) {
        if (need == null || need.trim().isEmpty()) {
            throw new IllegalArgumentException("Beneficiary need description cannot be empty.");
        }
        String cleanNeed = need.trim();
        if (!needs.contains(cleanNeed)) {
            needs.add(cleanNeed);
        }
    }

    /**
     * Marks a specific need as fulfilled and removes it from active needs.
     */
    public boolean fulfillNeed(String need) {
        if (need == null) {
            return false;
        }
        return needs.remove(need.trim());
    }

    /**
     * Package/domain helper maintaining the 1 -- 0..* association with ResourceDistribution.
     */
    public void addDistribution(ResourceDistribution distribution) {
        if (distribution != null && !distributions.contains(distribution)) {
            distributions.add(distribution);
        }
    }

    /**
     * Package/domain helper maintaining the 1 -- 0..* association with ImpactEvaluation.
     */
    public void addEvaluation(ImpactEvaluation evaluation) {
        if (evaluation != null && !evaluations.contains(evaluation)) {
            evaluations.add(evaluation);
        }
    }

    /**
     * Calculates the average program impact score across all recorded evaluations.
     */
    public double getAverageImpactScore() {
        if (evaluations.isEmpty()) {
            return 0.0;
        }
        int sum = 0;
        for (ImpactEvaluation eval : evaluations) {
            sum += eval.getImpactScore();
        }
        return (double) sum / evaluations.size();
    }

    @Override
    public void update(String message) {
        System.out.println("[Beneficiary Alert -> " + name + " | Address: " + address + "]: " + message);
    }

    public List<String> getNeeds() {
        return Collections.unmodifiableList(needs);
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = (address != null) ? address.trim() : "";
    }

    public List<ResourceDistribution> getDistributions() {
        return Collections.unmodifiableList(distributions);
    }

    public List<ImpactEvaluation> getEvaluations() {
        return Collections.unmodifiableList(evaluations);
    }

    @Override
    public String toString() {
        return "Beneficiary{id=" + userId + ", name='" + name + "', address='" + address
                + "', needs=" + needs + ", distributionsCount=" + distributions.size()
                + ", evaluationsCount=" + evaluations.size() + "}";
    }
}
