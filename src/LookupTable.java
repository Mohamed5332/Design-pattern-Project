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
    private static boolean loadedFromDatabase = false;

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
            ensureLoaded();
            for (LookupTable entry : entries) {
                if (entry.lookupId == lookupId)
                    throw new IllegalStateException("Lookup ID already exists: " + lookupId);
            }
            // Soft-deleted rows are not loaded into memory, so check the database for them too.
            if (!DatabaseConnection.getInstance().queryPreparedRows(
                    "SELECT lookupId FROM LookupTable WHERE lookupId = ?", lookupId).isEmpty())
                throw new IllegalStateException("Lookup ID already exists: " + lookupId);
            applyPendingValue();
            entries.add(this);
        }
        DatabaseConnection.getInstance().executeQuery(
                "INSERT INTO LookupTable (lookupId, category, value, isActive) VALUES ("
                + lookupId + ", '" + sql(category) + "', '" + sql(value) + "', TRUE)");
    }

    public static List<LookupTable> readEntries(String cat) {
        synchronized (entries) {
            ensureLoaded();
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

    /** Active lookup entries saved in the database (the same objects readEntries returns). */
    public static List<LookupTable> loadFromDatabase(String cat) {
        return readEntries(cat);
    }

    /** Next free lookup ID, continuing after the highest ID saved in the database. */
    public static int nextLookupId() {
        synchronized (entries) {
            ensureLoaded();
            int next = DatabaseConnection.getInstance().getNextId("LookupTable", "lookupId", 1);
            for (LookupTable entry : entries) {
                next = Math.max(next, entry.lookupId + 1);
            }
            return next;
        }
    }

    /** Loads the saved active entries once, so they survive a restart. Call while holding the entries lock. */
    private static void ensureLoaded() {
        if (loadedFromDatabase) return;
        loadedFromDatabase = true;
        for (LookupTable saved : DatabaseConnection.getInstance().loadLookupEntries(null)) {
            boolean alreadyInMemory = false;
            for (LookupTable entry : entries) {
                if (entry.lookupId == saved.lookupId) alreadyInMemory = true;
            }
            if (!alreadyInMemory) entries.add(saved);
        }
    }

    public void updateEntry() {
        synchronized (entries) {
            ensureLoaded();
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
            ensureLoaded();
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
