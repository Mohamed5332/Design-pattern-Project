/**
 * Task Owner: Mohamed Ghoneem
 * Module: System Integration (Page 2 of UML Class Diagram)
 * Design Pattern: Command Pattern — Concrete Command (Receiver: NonProfitFacade)
 *
 * Distributes a resource to a beneficiary. It stores the created distribution
 * so undo() can reverse exactly that delivery.
 */
public class DistributeResourceCommand implements Command {
    private final NonProfitFacade facade;
    private final int beneficiaryId;
    private final String resourceType;
    private final int quantity;
    private ResourceDistribution distribution;

    public DistributeResourceCommand(NonProfitFacade facade, int beneficiaryId, String resourceType, int quantity) {
        if (facade == null) {
            throw new IllegalArgumentException("Facade cannot be null.");
        }
        this.facade = facade;
        this.beneficiaryId = beneficiaryId;
        this.resourceType = resourceType;
        this.quantity = quantity;
    }

    @Override
    public void execute() {
        distribution = facade.distributeResource(beneficiaryId, resourceType, quantity);
    }

    @Override
    public void undo() {
        if (distribution != null) {
            facade.reverseDistribution(distribution);
            distribution = null;
        }
    }

    @Override
    public String getDescription() {
        return "Distribute " + quantity + "x '" + resourceType + "' to beneficiary #" + beneficiaryId;
    }
}
