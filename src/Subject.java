/**
 * Shared Team Interface (Observer Pattern — Page 3 of UML Class Diagram).
 * Placeholder so the system compiles; replace with the Event module owner's version.
 * Implemented by Donation and Event.
 */
public interface Subject {
    void attach(Observer o);

    void detach(Observer o);

    void notifyObservers(String msg);
}
