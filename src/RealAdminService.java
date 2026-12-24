import java.util.ArrayList;
import java.util.List;

/**
 * Owner: Mohamed Mahdy (22P0089)
 * Module: Admin Services
 * Design Pattern: Proxy Pattern (Real Subject).
 */
public class RealAdminService implements AdminService {
    private List<LookupTable> lookupEntries;

    public RealAdminService() {
        this.lookupEntries = new ArrayList<>();
    }

    @Override
    public void manageLookupEntry(String act, LookupTable entry) {
        if (act == null) throw new IllegalArgumentException("Action cannot be null.");
        if (entry == null) throw new IllegalArgumentException("Lookup entry cannot be null.");
        switch (act.trim().toUpperCase()) {
            case "CREATE":
                entry.createEntry();
                if (!lookupEntries.contains(entry)) lookupEntries.add(entry);
                break;
            case "UPDATE":
                entry.updateEntry();
                break;
            case "DELETE":
                entry.deleteEntry();
                break;
            default:
                throw new IllegalArgumentException("Unsupported lookup action: " + act
                        + ". Allowed actions: CREATE, UPDATE, DELETE.");
        }
    }

    @Override
    public void manageUserAccount(User user) {
        if (user == null) throw new IllegalArgumentException("User cannot be null.");
        System.out.println("[AdminService] Account reviewed for " + user.getName()
                + " (ID: " + user.getUserId() + ").");
    }

    @Override
    public String viewAdminReports() {
        List<LookupTable> active = LookupTable.readEntries(null);
        StringBuilder report = new StringBuilder("=== Admin System Report ===\n");
        report.append("Active lookup entries: ").append(active.size()).append('\n');
        for (LookupTable entry : active) report.append(" - ").append(entry).append('\n');
        report.append("Entries managed by this service: ").append(lookupEntries.size());
        return report.toString();
    }
}
