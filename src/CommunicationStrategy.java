/**
 * Task Owner: Mohamed Magdy
 * Module: Communication Module (Page 3 of UML Class Diagram)
 * Design Patterns:
 *   1. Strategy Pattern — Strategy Interface
 *   2. Adapter Pattern  — Target Interface (implemented by SocialMediaAdapter)
 *
 * Defines a uniform contract for sending messages to any User in the non-profit
 * organization (Donors, Volunteers, Beneficiaries, Admins) across interchangeable
 * communication channels.
 */
public interface CommunicationStrategy {
    void send(User user, String msg);
}
