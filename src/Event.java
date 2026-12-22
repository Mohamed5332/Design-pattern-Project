import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * Shared Team Class (Event Module — Page 3 of UML Class Diagram).
 * Placeholder so the Command/Facade layer compiles and runs; replace with the
 * Event module owner's version (with EventState / State Pattern).
 */
public class Event implements Subject {
    private int eventId;
    private String title;
    private String eventType;
    private Date date;
    private String location;
    private int capacity;
    private List<EventRegistration> registrations;
    private List<Observer> observers;

    public Event(int eventId, String title, String eventType, String location, int capacity) {
        this.eventId = eventId;
        this.title = title;
        this.eventType = eventType;
        this.date = new Date();
        this.location = location;
        this.capacity = capacity;
        this.registrations = new ArrayList<>();
        this.observers = new ArrayList<>();
    }

    public void addRegistration(EventRegistration registration) {
        if (registrations.size() >= capacity) {
            throw new IllegalStateException("Event \"" + title + "\" is full.");
        }
        registrations.add(registration);
    }

    public void removeRegistration(EventRegistration registration) {
        registrations.remove(registration);
    }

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
        for (Observer o : observers) {
            o.update(msg);
        }
    }

    public int getEventId()       { return eventId; }
    public String getTitle()      { return title; }
    public String getEventType()  { return eventType; }
    public Date getDate()         { return date; }
    public String getLocation()   { return location; }
    public int getCapacity()      { return capacity; }
    public List<EventRegistration> getRegistrations() { return Collections.unmodifiableList(registrations); }
}
