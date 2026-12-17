import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BookingManager {

    private final Map<String, StudySpace> lookup_spaces = new LinkedHashMap<>(); // SPACE ID = Study space lookup
    private final List<Booking> confirmed_booking = new ArrayList<>();           // List for clash checks
    private final BookingRepository repository;
    private final SpaceRepository spaceRepository;

    public BookingManager(BookingRepository repository, SpaceRepository spaceRepository) throws IOException {
        this.repository = repository; // Storing the repository
        this.spaceRepository = spaceRepository;
        repository.initialise();      // Making sure the CSV file and

        //      ADDING SPACES
        for (StudySpace space : spaceRepository.loadAll()) {
            addingSpace(space);
        }
        if (lookup_spaces.isEmpty()) {
            throw new IOException("No valid study spaces were loaded from the spaces file");
        }
        /*addingSpace(new QuietRoom("Q101", "Library Quiet Room 1", 1));    // create the available rooms
        addingSpace(new QuietRoom("Q102", "Library Quiet Room 2", 1));    // each is a StudySpace (polymorphism)
        addingSpace(new GroupRoom("G201", "Group Study Room 1", 6));      // a group room for up to 6
        addingSpace(new GroupRoom("G202", "Group Study Room 2", 8));*/

        for (Booking b : repository.loadAll()) {
            if (b.getStatus() == BookingStatus.CONFIRMED) {
                confirmed_booking.add(b);
            }
        }
    }

    private void addingSpace(StudySpace space) {
        lookup_spaces.put(space.getSpaceID(), space);
    }

    /*public boolean spaceExists(String spaceID) {
        return lookup_spaces.containsKey(spaceID.toUpperCase());
    }

    public Collection<StudySpace> getSpaces() {
        return Collections.unmodifiableCollection(lookup_spaces.values());
    }*/
    public synchronized boolean spaceExists(String spaceID) {      // synchronized now
        return lookup_spaces.containsKey(spaceID.toUpperCase());
    }

    public synchronized Collection<StudySpace> getSpaces() {       // synchronized now
        return Collections.unmodifiableList(new ArrayList<>(lookup_spaces.values()));  // a read-only COPY, so later additions can't disturb a reader
    }

    public synchronized  Booking processBooking(String studentID, String spaceID, LocalDate date, LocalTime start, LocalTime end) throws IOException {
        String ID = spaceID.toUpperCase();
        BookingStatus status;

        if (spaceExists(ID) && isAvailable(ID, date, start, end)) {
            status = BookingStatus.CONFIRMED;
        } else {
            status = BookingStatus.REJECTED;
        }

        Booking booking = new Booking(studentID, ID, date, start, end, status);
        repository.append(booking);
        if (status == BookingStatus.CONFIRMED) {
            confirmed_booking.add(booking);
        }
        return booking;
    }

    private boolean isAvailable(String spaceID, LocalDate date, LocalTime start, LocalTime end) {
        for (Booking existing : confirmed_booking) {
            if (existing.overlaps(spaceID, date, start, end)) {
                return false;
            }
        }
        return true;
    }

    //      ADMIN ACTION: ADDING SPACES
    public synchronized StudySpace addSpace(String id, String name, int capacity,String type) throws IOException, ValidationException {
        String spaceID = id.toUpperCase();

        if (spaceExists(spaceID)) {
            throw new ValidationException("Study space " + spaceID + " already exists.");
        }

        StudySpace space = SpaceRepository.create(spaceID, name, capacity, type);
        spaceRepository.append(space);
        addingSpace(space);
        return space;
    }

}
