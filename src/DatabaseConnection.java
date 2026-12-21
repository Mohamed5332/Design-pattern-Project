/**
 * Shared Team Singleton Class (Singleton Pattern — Page 1 of UML Class Diagram).
 * Used by ResourceDistribution and ImpactEvaluation to persist records.
 */
public class DatabaseConnection {
    private static DatabaseConnection instance;
    private String connectionUrl;

    private DatabaseConnection() {
        this.connectionUrl = "jdbc:mysql://localhost:3306/nonprofit_db";
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public void executeQuery(String sql) {
        System.out.println("   [DB Singleton] Executed SQL: " + sql);
    }

    public String getConnectionUrl() {
        return connectionUrl;
    }
}
