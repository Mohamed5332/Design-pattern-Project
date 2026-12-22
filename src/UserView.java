import java.util.List;

/**
 * Task Owner: Mohamed Ghoneem
 * Module: User Side MVC (Page 1 of UML Class Diagram)
 * Design Pattern: MVC — View
 *
 * Console view for the user side. It only displays data it is given; it never
 * talks to the facade or changes the model.
 */
public class UserView {

    public void showHeader(String title) {
        System.out.println();
        System.out.println("==================== " + title + " ====================");
    }

    public void showSuccess(String message) {
        System.out.println("[OK] " + message);
    }

    public void showError(String message) {
        System.out.println("[ERROR] " + message);
    }

    public void showUser(User user) {
        System.out.println("  #" + user.getUserId() + " " + user.getName() + " [" + user.getRole() + "]");
        System.out.println("     Contact       : " + user.getContactInfo());
        System.out.println("     Registrations : " + user.getRegistrations().size());
        if (user instanceof Beneficiary) {
            Beneficiary b = (Beneficiary) user;
            System.out.println("     Address       : " + b.getAddress());
            System.out.println("     Active needs  : " + b.getNeeds());
            System.out.println("     Distributions : " + b.getDistributions().size());
            System.out.printf("     Avg impact    : %.1f / 10%n", b.getAverageImpactScore());
        }
    }

    public void showUsers(List<User> users) {
        if (users.isEmpty()) {
            System.out.println("  (no users registered)");
            return;
        }
        for (User user : users) {
            showUser(user);
        }
    }

    public void showHistory(List<String> history) {
        System.out.println("  Action history (latest first):");
        if (history.isEmpty()) {
            System.out.println("    (empty)");
            return;
        }
        for (int i = 0; i < history.size(); i++) {
            System.out.println("    " + (i + 1) + ". " + history.get(i));
        }
    }
}
