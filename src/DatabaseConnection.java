import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Shared Team Singleton Class (Singleton Pattern — Page 1 of UML Class Diagram).
 * Persists SQL operations to an embedded SQLite database (nonprofit.db) via JDBC
 * when the SQLite JDBC driver is on the classpath, and falls back gracefully to
 * console SQL logging if run without external JARs.
 */
public class DatabaseConnection {
    private static final String DEFAULT_URL = "jdbc:sqlite:nonprofit.db";
    private static final Pattern SAFE_IDENTIFIER = Pattern.compile("^[A-Za-z_][A-Za-z0-9_]*$");
    private static final Pattern EVENT_STATE_UPDATE = Pattern.compile(
            "^UPDATE\\s+events\\s+SET\\s+state\\s*=\\s*'([^']*)'\\s+WHERE\\s+id\\s*=\\s*(\\d+)\\s*;?$",
            Pattern.CASE_INSENSITIVE);

    private static final String[] SCHEMA_STATEMENTS = {
        "CREATE TABLE IF NOT EXISTS LookupTable ("
                + "lookupId INTEGER PRIMARY KEY, "
                + "category TEXT NOT NULL, "
                + "value TEXT NOT NULL, "
                + "isActive BOOLEAN NOT NULL DEFAULT 1)",
        "CREATE TABLE IF NOT EXISTS Users ("
                + "userId INTEGER PRIMARY KEY, "
                + "name TEXT NOT NULL, "
                + "email TEXT, "
                + "phone TEXT, "
                + "role TEXT NOT NULL)",
        "CREATE TABLE IF NOT EXISTS donations ("
                + "id INTEGER PRIMARY KEY, "
                + "donor_id INTEGER NOT NULL, "
                + "amount REAL NOT NULL, "
                + "status TEXT NOT NULL DEFAULT 'COMPLETED', "
                + "created_at TEXT DEFAULT CURRENT_TIMESTAMP)",
        "CREATE TABLE IF NOT EXISTS resource_distributions ("
                + "id INTEGER PRIMARY KEY, "
                + "beneficiary_id INTEGER NOT NULL, "
                + "resource_type TEXT NOT NULL, "
                + "quantity INTEGER NOT NULL, "
                + "dist_date TEXT DEFAULT CURRENT_TIMESTAMP)",
        "CREATE TABLE IF NOT EXISTS events ("
                + "id INTEGER PRIMARY KEY, "
                + "title TEXT, "
                + "event_type TEXT, "
                + "location TEXT, "
                + "capacity INTEGER, "
                + "state TEXT NOT NULL DEFAULT 'Planned')",
        "CREATE TABLE IF NOT EXISTS event_registrations ("
                + "id INTEGER PRIMARY KEY, "
                + "user_id INTEGER NOT NULL, "
                + "event_id INTEGER NOT NULL, "
                + "ticket TEXT NOT NULL, "
                + "attended BOOLEAN NOT NULL DEFAULT 0)",
        "CREATE TABLE IF NOT EXISTS impact_evaluations ("
                + "id INTEGER PRIMARY KEY, "
                + "beneficiary_id INTEGER NOT NULL, "
                + "program_name TEXT NOT NULL, "
                + "score INTEGER NOT NULL, "
                + "notes TEXT, "
                + "evaluated_at TEXT DEFAULT CURRENT_TIMESTAMP)"
    };

    private static DatabaseConnection instance;
    private String connectionUrl;
    private Connection connection;
    private boolean connected;

    private DatabaseConnection() {
        this.connectionUrl = DEFAULT_URL;
        connect();
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    private void connect() {
        try {
            Class.forName("org.sqlite.JDBC");
            this.connection = DriverManager.getConnection(connectionUrl);
            this.connected = true;
            initializeSchema();
            Runtime.getRuntime().addShutdownHook(new Thread(this::close));
        } catch (ClassNotFoundException e) {
            this.connected = false;
            System.out.println("   [DB Singleton] SQLite JDBC driver not on classpath; running in SQL log mode. "
                    + "Use -cp \"out;lib/*\" (Windows) or -cp \"out:lib/*\" (Linux/macOS) for real persistence.");
        } catch (SQLException e) {
            this.connected = false;
            System.err.println("   [DB Singleton] Could not open SQLite database (" + e.getMessage()
                    + "); falling back to SQL log mode.");
        }
    }

    private void initializeSchema() throws SQLException {
        Path schemaPath = Paths.get("schema.sql");
        if (Files.isRegularFile(schemaPath)) {
            try {
                String content = Files.readString(schemaPath, StandardCharsets.UTF_8);
                String[] rawStatements = content.split(";");
                try (Statement stmt = connection.createStatement()) {
                    for (String raw : rawStatements) {
                        String cleaned = stripComments(raw).trim();
                        if (!cleaned.isEmpty()) {
                            stmt.execute(cleaned);
                        }
                    }
                }
                return;
            } catch (IOException ignored) {
                // Fall back to embedded DDL below if schema.sql cannot be read.
            }
        }
        try (Statement stmt = connection.createStatement()) {
            for (String ddl : SCHEMA_STATEMENTS) {
                stmt.execute(ddl);
            }
        }
    }

    private static String stripComments(String sql) {
        StringBuilder sb = new StringBuilder();
        for (String line : sql.split("\\R")) {
            String trimmed = line.trim();
            if (!trimmed.startsWith("--")) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString();
    }

    public synchronized void executeQuery(String sql) {
        if (sql == null || sql.trim().isEmpty()) {
            throw new IllegalArgumentException("SQL statement cannot be null or empty.");
        }
        String trimmed = sql.trim();

        if (!connected || connection == null) {
            System.out.println("   [DB Singleton] Executed SQL: " + trimmed);
            return;
        }

        String executableSql = makeIdempotentInsert(trimmed);
        try (Statement stmt = connection.createStatement()) {
            if (executableSql.toUpperCase().startsWith("SELECT")) {
                try (ResultSet rs = stmt.executeQuery(executableSql)) {
                    int count = 0;
                    while (rs.next()) {
                        count++;
                    }
                    System.out.println("   [DB Singleton | SQLite] Executed SQL (" + count + " row(s)): " + trimmed);
                }
            } else {
                int affected = stmt.executeUpdate(executableSql);
                if (affected == 0) {
                    affected = upsertMissingEventIfApplicable(stmt, trimmed);
                }
                System.out.println("   [DB Singleton | SQLite] Persisted SQL (" + affected + " row(s)): " + trimmed);
            }
        } catch (SQLException e) {
            System.err.println("   [DB Singleton | SQLite ERROR] " + e.getMessage() + " | SQL: " + trimmed);
        }
    }

    /**
     * Executes a parameterized INSERT/UPDATE/DELETE using PreparedStatement, safely handling
     * quotes, apostrophes (e.g., "Mona's family"), and preventing SQL injection.
     */
    public synchronized int executePreparedUpdate(String sql, Object... params) {
        if (sql == null || sql.trim().isEmpty()) {
            throw new IllegalArgumentException("SQL statement cannot be null or empty.");
        }
        String trimmed = sql.trim();

        if (!connected || connection == null) {
            System.out.println("   [DB Singleton] Executed Prepared SQL: " + trimmed
                    + " | params=" + Arrays.toString(params));
            return 0;
        }

        String executableSql = makeIdempotentInsert(trimmed);
        try (PreparedStatement ps = connection.prepareStatement(executableSql)) {
            bindParameters(ps, params);
            int affected = ps.executeUpdate();
            System.out.println("   [DB Singleton | SQLite] Persisted Prepared SQL (" + affected + " row(s)): "
                    + trimmed + " | params=" + Arrays.toString(params));
            return affected;
        } catch (SQLException e) {
            System.err.println("   [DB Singleton | SQLite ERROR] " + e.getMessage() + " | SQL: " + trimmed);
            return 0;
        }
    }

    /**
     * Returns the next unused ID for a table by continuing after MAX(idColumn) in SQLite,
     * or returns startId if the table is empty or running in log-only mode.
     */
    public synchronized int getNextId(String table, String idColumn, int startId) {
        if (table == null || !SAFE_IDENTIFIER.matcher(table).matches()
                || idColumn == null || !SAFE_IDENTIFIER.matcher(idColumn).matches()) {
            throw new IllegalArgumentException("Invalid table or column identifier.");
        }
        if (!connected || connection == null) {
            return startId;
        }
        String sql = "SELECT MAX(" + idColumn + ") FROM " + table;
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                int maxId = rs.getInt(1);
                if (!rs.wasNull() && maxId >= startId) {
                    return maxId + 1;
                }
            }
        } catch (SQLException e) {
            System.err.println("   [DB Singleton | SQLite ERROR] Could not compute next ID for "
                    + table + ": " + e.getMessage());
        }
        return startId;
    }

    /**
     * Reads active LookupTable entries directly from SQLite using a PreparedStatement,
     * optionally filtered by category (pass null or empty string for all active entries).
     */
    public synchronized List<LookupTable> loadLookupEntries(String category) {
        if (!connected || connection == null) {
            return Collections.emptyList();
        }
        boolean hasCategory = category != null && !category.trim().isEmpty();
        String sql = hasCategory
                ? "SELECT lookupId, category, value FROM LookupTable WHERE isActive = 1 AND LOWER(category) = LOWER(?) ORDER BY lookupId"
                : "SELECT lookupId, category, value FROM LookupTable WHERE isActive = 1 ORDER BY lookupId";
        List<LookupTable> result = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (hasCategory) {
                ps.setString(1, category.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new LookupTable(
                            rs.getInt("lookupId"),
                            rs.getString("category"),
                            rs.getString("value")));
                }
            }
        } catch (SQLException e) {
            System.err.println("   [DB Singleton | SQLite ERROR] Could not load LookupTable entries: "
                    + e.getMessage());
        }
        return Collections.unmodifiableList(result);
    }

    /**
     * Converts plain INSERT INTO into INSERT OR REPLACE INTO so fixed-ID demo rows
     * update cleanly across repeated runs without failing on PK conflicts.
     */
    private static String makeIdempotentInsert(String sql) {
        if (sql.regionMatches(true, 0, "INSERT INTO ", 0, "INSERT INTO ".length())) {
            return "INSERT OR REPLACE INTO " + sql.substring("INSERT INTO ".length());
        }
        return sql;
    }

    private static void bindParameters(PreparedStatement ps, Object... params) throws SQLException {
        if (params == null) {
            return;
        }
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }

    /**
     * Event.setState() runs UPDATE events without an earlier INSERT; if no row exists yet,
     * insert the event state row so the events table stays populated.
     */
    private static int upsertMissingEventIfApplicable(Statement stmt, String sql) throws SQLException {
        Matcher matcher = EVENT_STATE_UPDATE.matcher(sql);
        if (matcher.matches()) {
            String state = matcher.group(1);
            int id = Integer.parseInt(matcher.group(2));
            try (PreparedStatement ps = stmt.getConnection().prepareStatement(
                    "INSERT OR REPLACE INTO events (id, state) VALUES (?, ?)")) {
                ps.setInt(1, id);
                ps.setString(2, state);
                return ps.executeUpdate();
            }
        }
        return 0;
    }

    /** Executes a SELECT query and returns formatted rows (empty list if in log-only mode). */
    public synchronized List<String> queryRows(String selectSql) {
        return queryPreparedRows(selectSql);
    }

    /** Executes a parameterized SELECT query via PreparedStatement and returns formatted rows. */
    public synchronized List<String> queryPreparedRows(String selectSql, Object... params) {
        if (selectSql == null || selectSql.trim().isEmpty()) {
            throw new IllegalArgumentException("SELECT query cannot be null or empty.");
        }
        List<String> rows = new ArrayList<>();
        if (!connected || connection == null) {
            return rows;
        }
        try (PreparedStatement ps = connection.prepareStatement(selectSql.trim())) {
            bindParameters(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                int cols = meta.getColumnCount();
                while (rs.next()) {
                    StringBuilder row = new StringBuilder();
                    for (int i = 1; i <= cols; i++) {
                        if (i > 1) {
                            row.append(" | ");
                        }
                        row.append(meta.getColumnName(i)).append('=').append(rs.getObject(i));
                    }
                    rows.add(row.toString());
                }
            }
        } catch (SQLException e) {
            System.err.println("   [DB Singleton | SQLite ERROR] " + e.getMessage());
        }
        return rows;
    }

    /** Returns a summary of row counts across all tables in the SQLite database. */
    public synchronized String getDatabaseSummary() {
        if (!connected || connection == null) {
            return "DatabaseConnection running in SQL log mode (SQLite driver not loaded).";
        }
        String[] tables = {
            "LookupTable", "Users", "donations", "resource_distributions",
            "events", "event_registrations", "impact_evaluations"
        };
        StringBuilder sb = new StringBuilder("SQLite Database Summary (" + connectionUrl + "):");
        for (String table : tables) {
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + table)) {
                int count = rs.next() ? rs.getInt(1) : 0;
                sb.append("\n  - ").append(table).append(": ").append(count).append(" row(s)");
            } catch (SQLException e) {
                sb.append("\n  - ").append(table).append(": error (").append(e.getMessage()).append(')');
            }
        }
        return sb.toString();
    }

    public boolean isConnected() {
        return connected;
    }

    public String getConnectionUrl() {
        return connectionUrl;
    }

    public synchronized void close() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException ignored) {
                // Ignore errors during shutdown cleanup.
            } finally {
                connection = null;
                connected = false;
            }
        }
    }
}
