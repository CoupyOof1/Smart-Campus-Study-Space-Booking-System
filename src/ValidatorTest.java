public class ValidatorTest {
    public static void main(String[] args) throws Exception {
        //BookingManager manager = new BookingManager(new BookingRepository("bookings.csv"));

        check("good student ID",  () -> Validator.validateStudentID("st12345678"));
        check("empty student ID", () -> Validator.validateStudentID("   "));
        check("comma in ID",      () -> Validator.validateStudentID("st1,23"));
        //check("good space",       () -> Validator.validateSpaceID("q101", manager));
        //check("unknown space",    () -> Validator.validateSpaceID("ZZ999", manager));
        check("good date",        () -> Validator.validateDate("2027-01-15"));
        check("past date",        () -> Validator.validateDate("2020-01-01"));
        check("bad date text",    () -> Validator.validateDate("tomorrow"));
        check("impossible date",  () -> Validator.validateDate("2027-02-30"));
        check("good time",        () -> Validator.validateTime("09:30"));
        check("missing zero",     () -> Validator.validateTime("9:30"));
        check("25:00",            () -> Validator.validateTime("25:00"));
    }

    interface Test { Object run() throws Exception; }

    static void check(String name, Test t) {
        try {
            System.out.println(name + " -> OK: " + t.run());
        } catch (Exception e) {
            System.out.println(name + " -> REJECTED: " + e.getMessage());
        }
    }
}