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

}
