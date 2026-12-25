import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Owner: Mohamed Mahdy (22P0089)
 * Module: CRUD Lookup Tables
 * Design Pattern: CRUD model; uses Singleton persistence.
 */
public class LookupTable {
    private static final List<LookupTable> entries = new ArrayList<>();

    private int lookupId;
    private String category;
    private String value;
    private String pendingValue; // new value waiting for an authorized UPDATE
    private boolean isActive;

    public LookupTable(int lookupId, String category, String value) {
        if (lookupId <= 0) throw new IllegalArgumentException("Lookup ID must be positive.");
        if (category == null || category.trim().isEmpty())
            throw new IllegalArgumentException("Lookup category cannot be empty.");
        if (value == null || value.trim().isEmpty())
            throw new IllegalArgumentException("Lookup value cannot be empty.");
        this.lookupId = lookupId;
        this.category = category.trim();
        this.value = value.trim();
        this.isActive = true;
    }

    public void createEntry() {
        synchronized (entries) {
            for (LookupTable entry : entries) {
                if (entry.lookupId == lookupId)
                    throw new IllegalStateException("Lookup ID already exists: " + lookupId);
            }
            applyPendingValue();
            entries.add(this);
        }
        DatabaseConnection.getInstance().executeQuery(
                "INSERT INTO LookupTable (lookupId, category, value, isActive) VALUES ("
                + lookupId + ", '" + sql(category) + "', '" + sql(value) + "', TRUE)");
    }

    public static List<LookupTable> readEntries(String cat) {
        synchronized (entries) {
            List<LookupTable> result = new ArrayList<>();
            for (LookupTable entry : entries) {
                if (entry.isActive && (cat == null || cat.trim().isEmpty()
                        || entry.category.equalsIgnoreCase(cat.trim()))) {
                    result.add(entry);
                }
            }
            return Collections.unmodifiableList(result);
        }
    }

    /** Loads active lookup entries directly from the SQLite database. */
    public static List<LookupTable> loadFromDatabase(String cat) {
        return DatabaseConnection.getInstance().loadLookupEntries(cat);
    }

    public void updateEntry() {
        synchronized (entries) {
            if (!entries.contains(this) || !isActive)
                throw new IllegalStateException("Cannot update a lookup entry that is not active.");
            applyPendingValue();
        }
        DatabaseConnection.getInstance().executeQuery(
                "UPDATE LookupTable SET value = '" + sql(value)
                + "' WHERE lookupId = " + lookupId + " AND isActive = TRUE");
    }

    /** Soft delete: the record remains stored but is no longer returned by readEntries. */
    public void deleteEntry() {
        synchronized (entries) {
            if (!entries.contains(this) || !isActive)
                throw new IllegalStateException("Lookup entry is already deleted or does not exist.");
            isActive = false;
        }
        DatabaseConnection.getInstance().executeQuery(
                "UPDATE LookupTable SET isActive = FALSE WHERE lookupId = " + lookupId);
    }

    /** Forgets a requested value, for example when the proxy refuses the update. */
    public void discardChanges() {
        pendingValue = null;
    }

    private void applyPendingValue() {
        if (pendingValue != null) {
            value = pendingValue;
            pendingValue = null;
        }
    }

    private static String sql(String text) {
        return text.replace("'", "''");
    }

    public int getLookupId() { return lookupId; }
    public String getCategory() { return category; }
    public String getValue() { return value; }
    public boolean isActive() { return isActive; }

    /** Only requests the new value; it is applied when the entry is created or updated. */
    public void setValue(String value) {
        if (value == null || value.trim().isEmpty())
            throw new IllegalArgumentException("Lookup value cannot be empty.");
        this.pendingValue = value.trim();
    }

    @Override
    public String toString() {
        return "LookupTable{id=" + lookupId + ", category='" + category
                + "', value='" + value + "', active=" + isActive + "}";
    }
}
