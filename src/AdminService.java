import java.util.List;

/**
 * Owner: Mohamed Mahdy (22P0089)
 * Module: Admin Services
 * Design Pattern: Proxy Pattern (Subject interface).
 */
public interface AdminService {
    void manageLookupEntry(String act, LookupTable entry);
    List<LookupTable> readLookupEntries(String category);
    void manageUserAccount(User user);
    String viewAdminReports();
}
