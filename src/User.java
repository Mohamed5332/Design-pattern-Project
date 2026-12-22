import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Shared Team Base Class (Core User Hierarchy — Page 1 of UML Class Diagram).
 * Extended by Mohamed Magdy's Beneficiary class and used as the recipient type
 * across the Communication Module (NotificationService & CommunicationStrategy).
 */
public abstract class User implements Observer {
    protected int userId;
    protected String name;
    protected String email;
    protected String phone;
    protected String role;
    protected List<EventRegistration> registrations;

    public User(int userId, String name, String email, String phone, String role) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("User name cannot be null or empty.");
        }
        this.userId = userId;
        this.name = name.trim();
        this.email = (email != null) ? email.trim() : "";
        this.phone = (phone != null) ? phone.trim() : "";
        this.role = (role != null) ? role.trim() : "User";
        this.registrations = new ArrayList<>();
    }

    @Override
    public void update(String message) {
        System.out.println("[Observer Update -> " + role + " " + name + "]: " + message);
    }

    public String getContactInfo() {
        return name + " (Email: " + (email.isEmpty() ? "N/A" : email)
                + ", Phone: " + (phone.isEmpty() ? "N/A" : phone) + ")";
    }

    public void addRegistration(EventRegistration registration) {
        if (registration != null && !registrations.contains(registration)) {
            registrations.add(registration);
        }
    }

    public void removeRegistration(EventRegistration registration) {
        registrations.remove(registration);
    }

    public int getUserId()   { return userId; }
    public String getName()  { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getRole()  { return role; }

    public void setName(String name)   { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }

    public List<EventRegistration> getRegistrations() {
        return Collections.unmodifiableList(registrations);
    }
}
