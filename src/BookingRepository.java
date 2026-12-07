import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class BookingRepository {
    private static final String HEADER = "Timestamp,StudentID,SpaceID,Date,StartTime,EndTime,Status";
    private final Path filepath; // CSV File

    public BookingRepository(String fileName) {
        this.filepath = Paths.get(fileName);
    }

    //      CREATINF FILE
    // Creating the csv file with it headers if it doesn't exist.
    public void initialise() throws IOException {
        if (Files.notExists(filepath)) {
            Files.write(filepath, Collections.singletonList(HEADER));
        }
    }

    /*      ADDING BOOKING
    * */
    public synchronized  void append(Booking booking) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(filepath, StandardOpenOption.APPEND)) {
            writer.write(booking.toCsvLine()); // write the booking as one CSV line
            writer.newLine();                  // end the line so the next booking starts fresh
        }
    }

    /*      READS EVERY BOOKING
        Reads all the booking stored in the file
    * */
    public List<Booking> loadAll() throws IOException {
        List<Booking> bookings = new ArrayList<>(); // Collects the bookings
        List<String> lines = Files.readAllLines(filepath);

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            try {
                bookings.add(Booking.fromCsvLine(line));
            } catch (RuntimeException e) {
                System.out.print("Skipped damage line: " + (i + 1) + ": " + e.getMessage());
            }
        }
        return bookings;
    }
}
