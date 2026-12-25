import java.util.ArrayList;
import java.util.List;

/**
 * Task Owner: Kareem Younis - 22P0136
 * Module: Volunteer Management
 * Design Pattern: Iterator (Concrete Aggregate)
 */
public class VolunteerCollection implements Aggregate {
    private List<Volunteer> volunteers = new ArrayList<>();

    public void addVolunteer(Volunteer vol) {
        if (vol == null) {
            throw new IllegalArgumentException("Volunteer cannot be null.");
        }
        if (volunteers.contains(vol)) {
            throw new IllegalStateException(vol.getName() + " is already in the collection.");
        }
        volunteers.add(vol);
    }

    @Override
    public Iterator createIterator() {
        return new VolunteerIterator(this);
    }

    public int size() {
        return volunteers.size();
    }

    public Volunteer get(int index) {
        return volunteers.get(index);
    }
}
