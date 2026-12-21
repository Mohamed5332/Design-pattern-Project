/**
 * Shared Team Interface (Observer Pattern — Page 3 of UML Class Diagram).
 * Implemented by abstract class User so all user types (including Beneficiary)
 * can receive automatic notifications.
 */
public interface Observer {
    void update(String msg);
}
