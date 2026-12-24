/**
 * Owner: Mohamed Mahdy (22P0089)
 * Module: Admin Access Control
 * Design Pattern: Proxy Pattern (Protection Proxy).
 */
public class AdminServiceProxy implements AdminService {
    private RealAdminService realService;
    private User currentUser;

    public AdminServiceProxy(RealAdminService realService, User currentUser) {
        if (realService == null || currentUser == null)
            throw new IllegalArgumentException("Real service and current user are required.");
        this.realService = realService;
        this.currentUser = currentUser;
    }

    private boolean checkAdminAccess() {
        return currentUser instanceof Admin && "Admin".equalsIgnoreCase(currentUser.getRole());
    }

    private void requireAdmin(String action) {
        if (!checkAdminAccess())
            throw new IllegalStateException("Access denied: only an Admin can perform this operation.");
        Admin admin = (Admin) currentUser;
        if (!admin.hasPermission(action))
            throw new IllegalStateException("Access denied: admin level '" + admin.getAdminLevel()
                    + "' cannot perform " + action + ".");
    }

    @Override
    public void manageLookupEntry(String act, LookupTable entry) {
        if (act == null) throw new IllegalArgumentException("Action cannot be null.");
        requireAdmin(act);
        realService.manageLookupEntry(act, entry);
    }

    @Override
    public void manageUserAccount(User user) {
        requireAdmin("MANAGE_USER");
        realService.manageUserAccount(user);
    }

    @Override
    public String viewAdminReports() {
        requireAdmin("REPORT");
        return realService.viewAdminReports();
    }
}
