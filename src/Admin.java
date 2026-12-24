/**
 * Owner: Mohamed Mahdy (22P0089)
 * Module: Admin Access Control / User Hierarchy
 * Design Pattern: MVC Model (Admin role).
 */
public class Admin extends User {
    private String adminLevel;

    public Admin(int userId, String name, String email, String phone, String adminLevel) {
        super(userId, name, email, phone, "Admin");
        if (adminLevel == null || adminLevel.trim().isEmpty()) {
            throw new IllegalArgumentException("Admin level cannot be empty.");
        }
        this.adminLevel = adminLevel.trim();
    }

    /**
     * SUPER_ADMIN: all actions; ADMIN/STANDARD: lookup CRUD and reports;
     * READ_ONLY/VIEWER: read and report actions only.
     */
    public boolean hasPermission(String act) {
        if (act == null || act.trim().isEmpty()) return false;
        String level = adminLevel.toUpperCase().replace('-', '_').replace(' ', '_');
        String action = act.trim().toUpperCase();
        if ("SUPER_ADMIN".equals(level) || "SUPER".equals(level)) return true;
        if ("ADMIN".equals(level) || "STANDARD".equals(level)) {
            return action.equals("CREATE") || action.equals("READ")
                    || action.equals("UPDATE") || action.equals("DELETE")
                    || action.equals("REPORT") || action.equals("MANAGE_USER");
        }
        if ("READ_ONLY".equals(level) || "VIEWER".equals(level)) {
            return action.equals("READ") || action.equals("REPORT");
        }
        return false;
    }

    public String getAdminLevel() { return adminLevel; }
}
