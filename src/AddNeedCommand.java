/**
 * Task Owner: Mohamed Ghoneem
 * Module: System Integration (Page 2 of UML Class Diagram)
 * Design Pattern: Command Pattern — Concrete Command (Receiver: NonProfitFacade)
 *
 * Adds a need to a beneficiary. undo() removes it again, but only if this
 * command was the one that added it (a need that already existed is left alone).
 */
public class AddNeedCommand implements Command {
    private final NonProfitFacade facade;
    private final int beneficiaryId;
    private final String need;
    private boolean added;

    public AddNeedCommand(NonProfitFacade facade, int beneficiaryId, String need) {
        if (facade == null) {
            throw new IllegalArgumentException("Facade cannot be null.");
        }
        if (need == null || need.trim().isEmpty()) {
            throw new IllegalArgumentException("Need cannot be empty.");
        }
        this.facade = facade;
        this.beneficiaryId = beneficiaryId;
        this.need = need.trim();
    }

    @Override
    public void execute() {
        boolean existed = facade.findBeneficiary(beneficiaryId).getNeeds().contains(need);
        facade.addNeed(beneficiaryId, need);
        added = !existed;
    }

    @Override
    public void undo() {
        if (added) {
            facade.removeNeed(beneficiaryId, need);
            added = false;
        }
    }

    @Override
    public String getDescription() {
        return "Add need '" + need + "' to beneficiary #" + beneficiaryId;
    }
}
