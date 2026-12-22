/**
 * Task Owner: Zakaria Alaa Eisa
 * Module: Registration & Notifications (Page 3 of UML Class Diagram)
 * Design Pattern: Observer Pattern — Observer
 *
 * Implemented by the abstract class User, so every kind of user (Donor,
 * Volunteer, Beneficiary, Admin) can be notified by any Subject.
 */
public interface Observer {
    void update(String msg);
}
