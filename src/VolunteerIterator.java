import java.util.NoSuchElementException;

/**
 * Task Owner: Kareem Younis - 22P0136
 * Module: Volunteer Management
 * Design Pattern: Iterator (Concrete Iterator)
 */
public class VolunteerIterator implements Iterator {
    private VolunteerCollection collection;
    private int currentIndex;

    public VolunteerIterator(VolunteerCollection collection) {
        if (collection == null) {
            throw new IllegalArgumentException("Collection cannot be null.");
        }
        this.collection = collection;
        this.currentIndex = 0;
    }

    @Override
    public boolean hasNext() {
        return currentIndex < collection.size();
    }

    @Override
    public Volunteer next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more volunteers.");
        }
        return collection.get(currentIndex++);
    }
}
