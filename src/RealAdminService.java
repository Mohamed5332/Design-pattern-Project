import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Owner: Mohamed Mahdy (22P0089)
 * Module: Admin Services
 * Design Pattern: Proxy Pattern (Real Subject).
 */
public class RealAdminService implements AdminService {
    // Shared by all service objects, like the lookup entries, so every admin sees the same accounts.
    private static final Map<Integer, User> accounts = new LinkedHashMap<>();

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
    public List<LookupTable> readLookupEntries(String category) {
        return LookupTable.readEntries(category);
    }

    /** Registers a new account, or saves the current details of an account already registered. */
    @Override
    public void manageUserAccount(User user) {
        if (user == null) throw new IllegalArgumentException("User cannot be null.");
        if (user.getUserId() <= 0) throw new IllegalArgumentException("User ID must be positive.");
        if (user.getName() == null || user.getName().trim().isEmpty())
            throw new IllegalArgumentException("User name cannot be empty.");

        User existing = accounts.get(user.getUserId());
        if (existing != null && existing != user)
            throw new IllegalStateException("User ID already belongs to another account: " + user.getUserId());

        if (existing == null) {
            accounts.put(user.getUserId(), user);
            DatabaseConnection.getInstance().executeQuery(
                    "INSERT INTO Users (userId, name, email, phone, role) VALUES (" + user.getUserId()
                    + ", '" + sql(user.getName()) + "', '" + sql(user.getEmail()) + "', '"
                    + sql(user.getPhone()) + "', '" + sql(user.getRole()) + "')");
            System.out.println("[AdminService] Account registered: " + describe(user));
        } else {
            DatabaseConnection.getInstance().executeQuery(
                    "UPDATE Users SET name = '" + sql(user.getName()) + "', email = '" + sql(user.getEmail())
                    + "', phone = '" + sql(user.getPhone()) + "' WHERE userId = " + user.getUserId());
            System.out.println("[AdminService] Account updated: " + describe(user));
        }
    }

    private static String describe(User user) {
        return "#" + user.getUserId() + " " + user.getName() + " [" + user.getRole() + "]";
    }

    private static String sql(String text) {
        return text == null ? "" : text.replace("'", "''");
    }

    @Override
    public String viewAdminReports() {
        List<LookupTable> active = LookupTable.readEntries(null);
        StringBuilder report = new StringBuilder("=== Admin System Report ===\n");
        report.append("Active lookup entries: ").append(active.size()).append('\n');
        for (LookupTable entry : active) report.append(" - ").append(entry).append('\n');
        report.append("Entries managed by this service: ").append(lookupEntries.size()).append('\n');
        report.append("Registered user accounts: ").append(accounts.size());
        for (User user : accounts.values()) report.append("\n - ").append(describe(user));
        return report.toString();
    }
}
