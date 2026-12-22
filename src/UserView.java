/**
 * Task Owner: Mohamed Ghoneem
 * Module: Presentation & Control (Page 1 of UML Class Diagram)
 * Design Pattern: MVC — View
 *
 * Console view for the logged-in user. It only displays data and sends the
 * user's requests to MainController (UserView 1 --> 1 MainController : sends requests).
 */
public class UserView {
    private User currentUser;
    private MainController controller;

    public UserView(User currentUser, MainController controller) {
        if (currentUser == null || controller == null) {
            throw new IllegalArgumentException("User and controller are required.");
        }
        this.currentUser = currentUser;
        this.controller = controller;
    }

    public void displayDashboard() {
        System.out.println("+------------------------------------------------");
        System.out.println("| Dashboard: " + currentUser.getName() + " [" + currentUser.getRole() + "]");
        System.out.println("| Contact  : " + currentUser.getContactInfo());
        System.out.println("| Events   : " + currentUser.getRegistrations().size() + " registration(s)");
        if (currentUser instanceof Donor) {
            Donor donor = (Donor) currentUser;
            System.out.println("| Donations: " + donor.getDonationHistory().size()
                    + " (total $" + String.format("%.2f", donor.getTotalDonated()) + ")");
        } else if (currentUser instanceof Volunteer) {
            Volunteer volunteer = (Volunteer) currentUser;
            System.out.println("| Tasks    : " + volunteer.getAssignedTasks().size()
                    + " | Hours: " + volunteer.getTotalHours());
        } else if (currentUser instanceof Beneficiary) {
            Beneficiary beneficiary = (Beneficiary) currentUser;
            System.out.println("| Needs    : " + beneficiary.getNeeds());
        }
        System.out.println("+------------------------------------------------");
    }

    public void showMessage(String msg) {
        System.out.println("[" + currentUser.getName() + "'s screen] " + msg);
    }

    // User actions: the view only forwards them to the controller.

    public void donate(DonationFactory factory, double amount) {
        if (currentUser instanceof Donor) {
            controller.handleDonation((Donor) currentUser, factory, amount);
        } else {
            showMessage("Only donors can make donations.");
        }
    }

    public void registerFor(Event event) {
        controller.handleEventRegistration(currentUser, event);
    }

    public void volunteerFor(VolunteerTask task) {
        if (currentUser instanceof Volunteer) {
            controller.handleVolunteerAssign((Volunteer) currentUser, task);
        } else {
            showMessage("Only volunteers can take tasks.");
        }
    }

    public void undo() {
        controller.handleUndo();
    }
}
