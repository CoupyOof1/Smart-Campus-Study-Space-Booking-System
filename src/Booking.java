import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Booking { // represents one booking request

    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");  // one shared format for every timestamp in the CSV

    private final LocalDateTime timestamp;  // when the server received the request
    private final String studentId;         // which student asked
    private final String spaceId;           // which study space they asked for
    private final LocalDate date;           // the booking date
    private final LocalTime startTime;      // requested start time
    private final LocalTime endTime;        // requested end time
    private final BookingStatus status;     // CONFIRMED or REJECTED

    public Booking(LocalDateTime timestamp, String studentId, String spaceId, LocalDate date, LocalTime startTime, LocalTime endTime, BookingStatus status) {
        this.timestamp = timestamp;            // keep the timestamp that was passed in
        this.studentId = studentId;            // store the student ID
        this.spaceId = spaceId;                // store the space ID
        this.date = date;                      // store the date
        this.startTime = startTime;            // store the start time
        this.endTime = endTime;                // store the end time
        this.status = status;                  // store the outcome
    }

    public Booking(String studentId, String spaceId, LocalDate date, LocalTime startTime, LocalTime endTime, BookingStatus status) {
        this(LocalDateTime.now(), studentId, spaceId, date, startTime, endTime, status);
    }

    public String getStudentId() { return studentId; }      // getter for the student ID
    public String getSpaceID() { return spaceId; }          // getter for the space ID
    public LocalDate getDate() { return date; }             // getter for the date
    public LocalTime getStartTime() { return startTime; }   // getter for the start time
    public LocalTime getEndTime() { return endTime; }       // getter for the end time
    public BookingStatus getStatus() { return status; }     // getter for the status

    // Does this existing booking clash with a requested slot?
    public boolean overlaps(String otherSpaceId, LocalDate otherDate,
                            LocalTime otherStart, LocalTime otherEnd) {  // the requested slot is passed in
        if (!spaceId.equals(otherSpaceId)) {    // different room: no clash possible
            return false;                       // so report no overlap
        }                                       // end of room check
        if (!date.equals(otherDate)) {          // different day: no clash possible
            return false;                       // so report no overlap
        }                                       // end of date check
        return otherStart.isBefore(endTime) && otherEnd.isAfter(startTime);  // times overlap if each starts before the other ends
    }                                           // end of overlaps

    public String toCsvLine() {                 // builds the line written to the CSV file
        return timestamp.format(TIMESTAMP_FORMAT) + ","   // timestamp as text, then a comma
                + studentId + ","               // student ID
                + spaceId + ","                 // space ID
                + date + ","                    // date prints as yyyy-MM-dd automatically
                + startTime + ","               // time prints as HH:mm automatically
                + endTime + ","                 // end time
                + status;                       // enum prints as its name, e.g. CONFIRMED
    }

    // Builds a Booking from one line of the CSV file
    public static Booking fromCsvLine(String line) {              // static: can be called without an existing Booking
        String[] p = line.split(",");                             // cut the line at every comma into an array of 7 parts
        if (p.length != 7) {                                      // a valid line has exactly 7 fields
            throw new IllegalArgumentException("Expected 7 fields but found " + p.length);  // reject damaged lines
        }                                                         // end of length check
        return new Booking(                                       // build and return the Booking
                LocalDateTime.parse(p[0], TIMESTAMP_FORMAT),      // part 0: timestamp text back into a LocalDateTime
                p[1],                                             // part 1: student ID
                p[2],                                             // part 2: space ID
                LocalDate.parse(p[3]),                            // part 3: date text into a LocalDate
                LocalTime.parse(p[4]),                            // part 4: start time text into a LocalTime
                LocalTime.parse(p[5]),                            // part 5: end time text into a LocalTime
                BookingStatus.valueOf(p[6]));                     // part 6: "CONFIRMED" text into the enum value
    }                                                             // end of fromCsvLine// end of toCsvLine

    @Override                                   // replacing Object's default toString()
    public String toString() {                  // handy for printing while testing
        return toCsvLine();                     // reuse the CSV format
    }                                           // end of toString
}                                               // end of the class