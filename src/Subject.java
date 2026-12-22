/**
 * Task Owner: Zakaria Alaa Eisa
 * Module: Registration & Notifications (Page 3 of UML Class Diagram)
 * Design Pattern: Observer Pattern — Subject
 *
 * Implemented by every class whose changes other objects want to hear about
 * (Event and Donation). The subject only knows the Observer interface, never
 * the concrete classes that are listening (Subject 0..* <>-- 0..* Observer : notifies).
 */
public interface Subject {
    void attach(Observer o);

    void detach(Observer o);

    void notifyObservers(String msg);
}
