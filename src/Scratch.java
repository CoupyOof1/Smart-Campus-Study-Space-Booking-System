import java.time.LocalDate;
import java.time.LocalTime;

public class Scratch {
    public static void main(String[] args) throws Exception {
        //BookingManager manager = new BookingManager(new BookingRepository("bookings.csv"));
        LocalDate d = LocalDate.of(2026, 12, 1);

        //System.out.println(manager.processBooking("st1", "Q101", d, LocalTime.of(10, 0), LocalTime.of(11, 0)).getStatus()); // CONFIRMED
        //System.out.println(manager.processBooking("st2", "Q101", d, LocalTime.of(10, 30), LocalTime.of(11, 30)).getStatus()); // REJECTED
        //System.out.println(manager.processBooking("st3", "Q101", d, LocalTime.of(11, 0), LocalTime.of(12, 0)).getStatus()); // CONFIRMED
    }
}