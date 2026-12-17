import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class SpaceRepository {
    private final Path filepath;

    public SpaceRepository(String fileName) {
        this.filepath = Paths.get(fileName);
    }

    //      READS EVERY VALID SPACE
    public List<StudySpace> loadAll() throws IOException {
        if (Files.notExists(filepath)) {
            throw new IOException("Study space file not found: " + filepath.toAbsolutePath());
        }

        List<StudySpace> spaces = new ArrayList<>(); // collect the room we read
        List<String> lines = Files.readAllLines(filepath);

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {continue;}

            try {
                spaces.add(parseLine(line));
            } catch (RuntimeException e) {
                System.out.println("Skipping damaged space line " + (i + 1) + ": " + e.getMessage());
            }
        }
        return spaces;
    }

    //      TURNING ONE CSV LINE INTO TYPE OF STUDYSPACE
    private StudySpace parseLine(String line) {
        String[] p = line.split(",");
        if (p.length != 4) {
            throw new IllegalArgumentException("Expected 4 fields but found " + p.length);  // reject damaged lines
        }

        String id = p[0].trim().toUpperCase();                 // room ID, upper case to match the lookups
        String name = p[1].trim();                             // readable name
        int capacity = Integer.parseInt(p[2].trim());          // text to number (throws NumberFormatException if invalid)
        String type = p[3].trim().toUpperCase();               // QUIET or GROUP

        if (id.isEmpty() || name.isEmpty()) {                  // both are required
            throw new IllegalArgumentException("ID and name are required");  // reject the line
        }                                                      // end of required-field check
        if (capacity < 1) {                                    // a room must hold at least one person
            throw new IllegalArgumentException("Capacity must be at least 1");  // reject the line
        }                                                      // end of capacity check

        /*switch (type) {                                        // choose the subclass from the Type column
            case "QUIET":                                      // quiet study room
                return new QuietRoom(id, name, capacity);      // create it
            case "GROUP":                                      // group study room
                return new GroupRoom(id, name, capacity);      // create it
            default:                                           // anything else is an error
                throw new IllegalArgumentException("Unknown room type '" + type + "'");  // reject the line
        }                                                      */ //end of switch
        return create(id, name, capacity, type);
    }

    public static StudySpace create(String id, String name, int capacity, String type) {
        switch (type.toUpperCase())
        {
            case "QUIET":
                return new QuietRoom(id, name, capacity);
            case "GROUP":
                return new GroupRoom(id, name, capacity);
            default:
                throw new IllegalArgumentException("Unknown room type '" + type + "'");
        }
    }

    //      APPEND
    public void append(StudySpace space) throws IOException {
        CsvUtil.appendLine(filepath, space.toCsvLine());
    }
}
