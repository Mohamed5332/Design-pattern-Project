/**
 * Task Owner: Mohamed Ghoneem
 * Module: Command Execution (Page 2 of UML Class Diagram)
 * Design Pattern: Command Pattern — Concrete Command (Receiver: Donation)
 *
 * Processes a donation, adds it to the donor's history and saves it.
 * undo() refunds it.
 */
public class MakeDonationCommand implements Command {
    private Donation donation;

    public MakeDonationCommand(Donation donation) {
        if (donation == null) {
            throw new IllegalArgumentException("Donation cannot be null.");
        }
        this.donation = donation;
    }

    @Override
    public void execute() {
        donation.processDonation();
        donation.getDonor().addDonation(donation);
        DatabaseConnection.getInstance().executeQuery("INSERT INTO donations (id, donor_id, amount) VALUES ("
                + donation.getDonationId() + ", " + donation.getDonor().getUserId() + ", " + donation.getAmount() + ")");
        donation.notifyObservers("Thank you! " + donation.getDetails() + " was received.");
    }

    @Override
    public void undo() {
        donation.getDonor().removeDonation(donation);
        DatabaseConnection.getInstance().executeQuery("UPDATE donations SET status = 'REFUNDED' WHERE id = "
                + donation.getDonationId());
        donation.notifyObservers(donation.getDetails() + " was cancelled and refunded.");
    }
}
