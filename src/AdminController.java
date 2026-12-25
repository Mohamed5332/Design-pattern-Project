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
        String report = adminService.viewAdminReports(); // access is checked before anything is printed
        System.out.println("[" + type.trim() + "]");
        System.out.println(report);
    }

    /** Read requests also go through the service, so the proxy checks them. */
    public List<LookupTable> readLookupEntries(String category) {
        return adminService.readLookupEntries(category);
    }

    public void manageUser(User user) {
        adminService.manageUserAccount(user);
    }
}
