/**
 * Owner: Mohamed Mahdy (22P0089)
 * Module: Admin pages, CRUD lookup and Singleton verification
 * Design Patterns: Singleton, Proxy, MVC.
 */
public class MohamedMahdyDemo {
    public static void main(String[] args) {
        System.out.println("\n===== MOHAMED MAHDY — ADMIN MODULE DEMO =====");

        // Singleton: both references must point to the same object.
        DatabaseConnection first = DatabaseConnection.getInstance();
        DatabaseConnection second = DatabaseConnection.getInstance();
        System.out.println("Singleton returns same instance: " + (first == second));

        Admin admin = new Admin(9001, "Mahdy Admin", "mahdy@example.com",
                "01000000000", "SUPER_ADMIN");
        AdminController controller = new AdminController(
                new AdminServiceProxy(new RealAdminService(), admin));
        AdminView view = new AdminView(admin, controller);

        view.displayAdminPages();

        // CRUD: create, read, update, and soft-delete a lookup entry.
        LookupTable donationType = new LookupTable(9001, "Donation Type", "Cash");
        view.manageLookup("CREATE", donationType);
        view.displayLookupManager();

        donationType.setValue("Online Cash");
        view.manageLookup("UPDATE", donationType);
        System.out.println("After update: " + controller.readLookupEntries("Donation Type"));

        view.manageLookup("DELETE", donationType);
        view.displayLookupManager();

        // User accounts: register a volunteer, then save a changed phone number.
        Volunteer volunteer = new Volunteer(9003, "Test Volunteer", "volunteer@example.com",
                "01000000002",
                java.util.Arrays.asList("First Aid"), "Weekends");
        view.manageUser(volunteer);
        volunteer.setPhone("01000000003");
        view.manageUser(volunteer);
        view.displaySystemReport("Monthly Admin Report");

        // Proxy: a donor is rejected before the real service is called.
        Donor donor = new Donor(9002, "Test Donor", "donor@example.com",
                "01000000001", "Individual");
        AdminService donorProxy = new AdminServiceProxy(new RealAdminService(), donor);
        try {
            donorProxy.manageLookupEntry("CREATE",
                    new LookupTable(9002, "Event Type", "Workshop"));
            System.out.println("ERROR: donor access was not blocked.");
        } catch (IllegalStateException expected) {
            System.out.println("Non-admin access correctly refused: " + expected.getMessage());
        }

        try {
            new AdminController(donorProxy).readLookupEntries(null);
            System.out.println("ERROR: donor could read the lookup entries.");
        } catch (IllegalStateException expected) {
            System.out.println("Non-admin reading correctly refused: " + expected.getMessage());
        }

        // Proxy: a view-only admin can read, but a refused update must not change the value.
        LookupTable eventType = new LookupTable(9004, "Event Type", "Workshop");
        view.manageLookup("CREATE", eventType);
        Admin viewer = new Admin(9005, "View Only Admin", "viewer@example.com",
                "01000000004", "VIEWER");
        AdminController viewerController = new AdminController(
                new AdminServiceProxy(new RealAdminService(), viewer));
        eventType.setValue("Changed by viewer");
        try {
            viewerController.manageLookup("UPDATE", eventType);
            System.out.println("ERROR: view-only update was not blocked.");
        } catch (IllegalStateException expected) {
            System.out.println("View-only update correctly refused: " + expected.getMessage());
        }
        System.out.println("Value is still: " + viewerController.readLookupEntries("Event Type"));

        System.out.println("===== END OF MAHDY DEMO =====");
    }
}
