import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * Task Owner: Zakaria Alaa Eisa
 * Module: Event Management (Page 3 of UML Class Diagram)
 * Design Patterns: State Pattern — Context, Observer Pattern — Concrete Subject
 *
 * State   : registration and attendance rules are delegated to the current EventState.
 * Observer: attached users are notified when the event is updated, changes state
 *           or sends reminders.
 */
public class Event implements Subject {
    private int eventId;
    private String title;
    private String eventType;
    private Date date;
    private String location;
    private int capacity;
    private EventState state;
    private List<EventRegistration> registrations;
    private List<VolunteerTask> tasks;
    private List<Observer> observers;

    public Event(int eventId, String title, String eventType, String location, int capacity) {
        this(eventId, title, eventType, new Date(), location, capacity);
    }

    public Event(int eventId, String title, String eventType, Date date, String location, int capacity) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Event title cannot be null or empty.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Event date is required.");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Event capacity must be greater than zero.");
        }
        this.eventId = eventId;
        this.title = title.trim();
        this.eventType = eventType;
        this.date = date;
        this.location = location;
        this.capacity = capacity;
        this.state = new PlannedState();
        this.registrations = new ArrayList<>();
        this.tasks = new ArrayList<>();
        this.observers = new ArrayList<>();
        DatabaseConnection.getInstance().executePreparedUpdate(
                "INSERT INTO events (id, title, event_type, location, capacity, state) VALUES (?, ?, ?, ?, ?, ?)",
                eventId, this.title, eventType, location, capacity, state.toString());
    }

    // ---------- State Pattern ----------

    /** Used by the states to switch the event to another state. */
    public void setState(EventState state) {
        if (state == null) {
            throw new IllegalArgumentException("Event state cannot be null.");
        }
        this.state = state;
        DatabaseConnection.getInstance().executeQuery(
                "UPDATE events SET state = '" + state + "' WHERE id = " + eventId);
        notifyObservers("\"" + title + "\" is now " + state + ".");
    }

    /** Moves the event forward: Planned -> Ongoing -> Completed. */
    public void nextState() {
        state.nextState(this);
    }

    // ---------- Registration & attendance ----------

    /** Adds a registration if the current state allows it. */
    public void addRegistration(EventRegistration registration) {
        if (registration == null) {
            throw new IllegalArgumentException("Registration cannot be null.");
        }
        state.handleRegistration(this);
        for (EventRegistration existing : registrations) {
            if (existing.getUser() == registration.getUser()) {
                throw new IllegalStateException(registration.getUser().getName()
                        + " is already registered for \"" + title + "\".");
            }
        }
        registrations.add(registration);
        registration.setEvent(this);
    }

    public void removeRegistration(EventRegistration registration) {
        if (!registrations.contains(registration)) {
            return;
        }
        if (registration.isAttended()) {
            throw new IllegalStateException("Ticket " + registration.issueTicket()
                    + " was already used, the registration cannot be cancelled.");
        }
        registrations.remove(registration);
        registration.setEvent(null);
    }

    /** Checks in the holder of a ticket at the door. */
    public void checkIn(String ticketCode) {
        for (EventRegistration registration : registrations) {
            if (registration.issueTicket().equals(ticketCode)) {
                registration.markAttendance();
                return;
            }
        }
        throw new IllegalArgumentException("Ticket " + ticketCode + " is not valid for \"" + title + "\".");
    }

    public int getAttendanceCount() {
        int count = 0;
        for (EventRegistration registration : registrations) {
            if (registration.isAttended()) {
                count++;
            }
        }
        return count;
    }

    public int getAvailablePlaces() {
        return capacity - registrations.size();
    }

    public void addTask(VolunteerTask task) {
        if (task != null && !tasks.contains(task)) {
            tasks.add(task);
        }
    }

    // ---------- Observer Pattern ----------

    public void updateEvent(String info) {
        notifyObservers("Update for \"" + title + "\": " + info);
    }

    public void sendReminders() {
        notifyObservers("Reminder: \"" + title + "\" at " + location + ".");
    }

    @Override
    public void attach(Observer o) {
        if (o != null && !observers.contains(o)) {
            observers.add(o);
        }
    }

    @Override
    public void detach(Observer o) {
        observers.remove(o);
    }

    @Override
    public void notifyObservers(String msg) {
        // Iterate over a copy so an observer may detach itself while being notified.
        for (Observer o : new ArrayList<>(observers)) {
            o.update(msg);
        }
    }

    public int getEventId()       { return eventId; }
    public String getTitle()      { return title; }
    public String getEventType()  { return eventType; }
    public Date getDate()         { return date; }
    public String getLocation()   { return location; }
    public int getCapacity()      { return capacity; }
    public EventState getState()  { return state; }
    public List<EventRegistration> getRegistrations() { return Collections.unmodifiableList(registrations); }
    public List<VolunteerTask> getTasks()             { return Collections.unmodifiableList(tasks); }
}
