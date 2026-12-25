import java.util.List;

/**
 * Owner: Mohamed Mahdy (22P0089)
 * Module: Admin Presentation
 * Design Pattern: MVC View.
 */
public class AdminView {
    private Admin currentAdmin;
    private AdminController controller;

    public AdminView(Admin currentAdmin, AdminController controller) {
        if (currentAdmin == null || controller == null)
            throw new IllegalArgumentException("Admin and controller are required.");
        this.currentAdmin = currentAdmin;
        this.controller = controller;
    }

    public void displayAdminPages() {
        System.out.println("\n========== ADMIN MENU ==========");
        System.out.println("Welcome, " + currentAdmin.getName());
        System.out.println("Admin level: " + currentAdmin.getAdminLevel());
        System.out.println("1. Manage lookup tables");
        System.out.println("2. View system reports");
        System.out.println("3. Manage user accounts");
        System.out.println("================================");
    }

    public void displayLookupManager() {
        System.out.println("\n========== LOOKUP MANAGER ==========");
        List<LookupTable> entries = controller.readLookupEntries(null);
        if (entries.isEmpty()) {
            System.out.println("No active lookup entries.");
        } else {
            for (LookupTable entry : entries) System.out.println(entry);
        }
        System.out.println("====================================");
    }

    public void manageLookup(String action, LookupTable entry) {
        controller.manageLookup(action, entry);
    }

    public void manageUser(User user) {
        controller.manageUser(user);
    }

    public void displaySystemReport(String type) {
        controller.generateSystemReport(type);
    }
}
