import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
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
     * Converts plain INSERT INTO into INSERT OR REPLACE INTO so repeated demo runs
     * with fixed sample IDs update existing records cleanly instead of failing on PK conflicts.
     */
    private static String makeIdempotentInsert(String sql) {
        if (sql.regionMatches(true, 0, "INSERT INTO ", 0, "INSERT INTO ".length())) {
            return "INSERT OR REPLACE INTO " + sql.substring("INSERT INTO ".length());
        }
        return sql;
    }

    /**
     * Event.setState() runs UPDATE events without an earlier INSERT; if no row exists yet,
     * insert the event state row so the events table stays populated.
     */
    private static int upsertMissingEventIfApplicable(Statement stmt, String sql) throws SQLException {
        Matcher matcher = EVENT_STATE_UPDATE.matcher(sql);
        if (matcher.matches()) {
            String state = matcher.group(1).replace("'", "''");
            int id = Integer.parseInt(matcher.group(2));
            return stmt.executeUpdate(
                    "INSERT OR REPLACE INTO events (id, state) VALUES (" + id + ", '" + state + "')");
        }
        return 0;
    }

    /** Executes a SELECT query and returns formatted rows (empty list if in log-only mode). */
    public synchronized List<String> queryRows(String selectSql) {
        if (selectSql == null || selectSql.trim().isEmpty()) {
            throw new IllegalArgumentException("SELECT query cannot be null or empty.");
        }
        List<String> rows = new ArrayList<>();
        if (!connected || connection == null) {
            return rows;
        }
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(selectSql.trim())) {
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
