import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class Validator {
    private static final DateTimeFormatter FORMAT_TIME = DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);

    private static final LocalTime TIME_OPENING = LocalTime.of(8, 0);
    private static final LocalTime TIME_CLOSING = LocalTime.of(22,0);

    private Validator() {}

    //      VALIDATING STUDENT ID
    public static String validateStudentID(String input) throws ValidationException {
        if (input == null || input.trim().isEmpty()) {
            throw new ValidationException("Student_ID: Empty");
        }
        String id = input.trim();
        if (!id.matches("[A-Za-z0-9]{4,15}")) {
            throw new ValidationException("Student_ID: Must have 4-15 letters/digits");
        }
        return id;
    }

    //      STUDY-SPACE: ID REQUIRED & MUST EXIST
    public static String validateSpaceID(String input, BookingManager manager) throws ValidationException {
        //      (IF NOTHING TYPED)
        if (input == null || input.trim().isEmpty()){
            throw new ValidationException("StudySpace_ID: must not be empty");
        }
        String id = input.trim().toUpperCase();

        //      (ASKING MANAGER IF ROOM IS REAL)
        if (!manager.spaceExists(id)) {
            throw new ValidationException("Uknown study space '"+id+"'. Please choose from the list");
        }
        return id;
    }

    //      VALIDATING BOOKING-DATE
    public static LocalDate validateDate(String input) throws ValidationException {
        LocalDate date;
        try {
            date = LocalDate.parse(input.trim());
        } catch (DateTimeParseException | NullPointerException e) {
            throw new ValidationException("Warning: INVALID DATE");
        } if (date.isBefore(LocalDate.now())) {
            throw new ValidationException("Warning: Booking-Date should not be set in the past");
        }
        return date;
    }

    //      VALIDATING BOOKING-TIME
    public static LocalTime validateTime(String input)throws ValidationException {
        try {
            return LocalTime.parse(input.trim(), FORMAT_TIME);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new ValidationException("Warning: Invalid time.");
        }
    }

    //      START/END INSIDE OPENING HOURS
    public static void validateTimeRange(LocalTime start, LocalTime end) throws ValidationException {
        if (!end.isAfter(start)) {
            throw new ValidationException("WARNING: [End-Time] must go after [Start-Time]");
        } if (start.isBefore(TIME_OPENING) || end.isAfter(TIME_CLOSING)) {
            throw new ValidationException(("STUDY SPACE: OPEN FROM "+TIME_OPENING+"-"+TIME_CLOSING));
        }
    }

    // Account name: letters, spaces, hyphens and apostrophes
    public static String validateName(String input) throws ValidationException {
        if (input == null || !input.trim().matches("[A-Za-z][A-Za-z' -]{1,29}")) {  // 2-30 characters, starts with a letter
            throw new ValidationException("Name must be 2-30 letters (spaces, hyphens and apostrophes allowed).");
        }
        return input.trim();                                 // clean value
    }

    // Password: 6-20 characters, no spaces or commas (a comma would corrupt the CSV)
    public static String validatePassword(String input) throws ValidationException {
        if (input == null || !input.matches("[^,\\s]{6,20}")) {  // any characters except commas and whitespace
            throw new ValidationException("Password must be 6-20 characters with no spaces or commas.");
        }
        return input;                                        // passwords are not trimmed or altered
    }

    // New study space ID
    public static String validateNewSpaceId(String input) throws ValidationException {
        if (input == null || !input.trim().matches("[A-Za-z0-9]{3,10}")) {  // 3-10 letters or digits
            throw new ValidationException("Space ID must be 3-10 letters or digits (e.g. L301).");
        }
        return input.trim().toUpperCase();                   // IDs are stored in upper case
    }

    // Study space name: no commas
    public static String validateSpaceName(String input) throws ValidationException {
        if (input == null || !input.trim().matches("[A-Za-z0-9][A-Za-z0-9 '-]{2,39}")) {  // 3-40 characters
            throw new ValidationException("Space name must be 3-40 letters, digits or spaces (no commas).");
        }
        return input.trim();                                 // clean value
    }

    // Capacity: a whole number from 1 to 50
    public static Integer validateCapacity(String input) throws ValidationException {
        try {                                                // parsing can fail
            int capacity = Integer.parseInt(input.trim());   // text to number
            if (capacity < 1 || capacity > 50) {             // sensible limits
                throw new ValidationException("Capacity must be between 1 and 50.");
            }
            return capacity;                                 // valid
        } catch (NumberFormatException | NullPointerException e) {  // not a number
            throw new ValidationException("Capacity must be a whole number.");
        }
    }

    // Space type: QUIET or GROUP
    public static String validateSpaceType(String input) throws ValidationException {
        String type = (input == null) ? "" : input.trim().toUpperCase();  // normalise
        if (!type.equals("QUIET") && !type.equals("GROUP")) {  // only known types
            throw new ValidationException("Type must be QUIET or GROUP.");
        }
        return type;                                         // valid
    }

}
