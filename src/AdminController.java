import java.util.List;

/**
 * Owner: Mohamed Mahdy (22P0089)
 * Module: Admin Presentation & Control
 * Design Pattern: MVC Controller; uses the Proxy Pattern through AdminService.
 */
public class AdminController {
    private AdminService adminService;

    public AdminController(AdminService adminService) {
        if (adminService == null) throw new IllegalArgumentException("Admin service cannot be null.");
        this.adminService = adminService;
    }

    public void manageLookup(String action, LookupTable entry) {
        adminService.manageLookupEntry(action, entry);
    }

    public void generateSystemReport(String type) {
        if (type == null || type.trim().isEmpty())
            throw new IllegalArgumentException("Report type cannot be empty.");
        System.out.println("[" + type.trim() + "]");
        System.out.println(adminService.viewAdminReports());
    }

    /** Read requests are routed through the controller, not directly from the view to the model. */
    public List<LookupTable> readLookupEntries(String category) {
        return LookupTable.readEntries(category);
    }

    public void manageUser(User user) {
        adminService.manageUserAccount(user);
    }
}
