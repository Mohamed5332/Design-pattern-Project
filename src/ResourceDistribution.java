import java.util.Date;

/**
 * Task Owner: Mohamed Magdy
 * Module: Beneficiary Management (Page 4 of UML Class Diagram)
 *
 * Tracks the distribution of resources and services (e.g., food parcels,
 * medical supplies, financial/educational aid) delivered to a Beneficiary.
 */
public class ResourceDistribution {
    private int distributionId;
    private String resourceType;
    private int quantity;
    private Date date;

    // Bidirectional Association (Beneficiary "1" -- "0..*" ResourceDistribution : receives)
    private Beneficiary beneficiary;

    public ResourceDistribution(int distributionId, String resourceType, int quantity, Beneficiary beneficiary) {
        if (resourceType == null || resourceType.trim().isEmpty()) {
            throw new IllegalArgumentException("Resource type cannot be null or empty.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Resource quantity must be greater than zero.");
        }
        if (beneficiary == null) {
            throw new IllegalArgumentException("ResourceDistribution must be linked to a valid Beneficiary.");
        }

        this.distributionId = distributionId;
        this.resourceType = resourceType.trim();
        this.quantity = quantity;
        this.date = new Date();
        this.beneficiary = beneficiary;
    }

    /**
     * Records the resource distribution in the beneficiary's history and persists
     * it to the database via the DatabaseConnection Singleton.
     */
    public void recordDistribution() {
        beneficiary.addDistribution(this);

        String sql = "INSERT INTO resource_distributions (id, beneficiary_id, resource_type, quantity, dist_date) "
                + "VALUES (" + distributionId + ", " + beneficiary.getUserId()
                + ", '" + resourceType + "', " + quantity + ", CURRENT_TIMESTAMP)";
        DatabaseConnection.getInstance().executeQuery(sql);

        System.out.println("[RESOURCE DISTRIBUTED] #" + distributionId
                + " | Delivered " + quantity + "x '" + resourceType
                + "' to Beneficiary: " + beneficiary.getName()
                + " (" + beneficiary.getAddress() + ")");
    }

    public int getDistributionId()    { return distributionId; }
    public String getResourceType()   { return resourceType; }
    public int getQuantity()          { return quantity; }
    public Date getDate()             { return date; }
    public Beneficiary getBeneficiary() { return beneficiary; }

    public void setResourceType(String resourceType) {
        if (resourceType == null || resourceType.trim().isEmpty()) {
            throw new IllegalArgumentException("Resource type cannot be null or empty.");
        }
        this.resourceType = resourceType.trim();
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return "ResourceDistribution{id=" + distributionId + ", type='" + resourceType
                + "', qty=" + quantity + ", beneficiary='" + beneficiary.getName() + "'}";
    }
}
