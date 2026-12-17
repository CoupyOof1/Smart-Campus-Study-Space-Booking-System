import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class AccountRepository {
    private final Path filepath;

    public AccountRepository(String fileName) {
        this.filepath = Paths.get(fileName);
    }

    //      LOADING ACCOUNTS
    public List<Account> loadAll() throws IOException {
        if (Files.notExists(filepath)) {
            throw new IOException("Account file not found");
        }

        List<Account> accounts = new ArrayList<>();
        List<String> lines = Files.readAllLines(filepath);

        for (int i = 1; i < lines.size(); i++){
            String line = lines.get(i).trim();
            if (line.isEmpty()) {continue;}
            try {
                accounts.add(parseLine(line));
            } catch (RuntimeException e) {
                System.out.println("Skipping damaged account line " + (i + 1) + ": " + e.getMessage());
            }
        }
        return accounts;
    }

    //      ACCOUNT
    private Account parseLine(String line) {
        String[] p = line.split(",");                    // ID, Name, Password, Type
        if (p.length != 4) {                                   // a valid row has exactly 4 fields
            throw new IllegalArgumentException("Expected 4 fields but found " + p.length);  // reject it
        }                                                      // end of length check
        String id = p[0].trim();                               // trim handles "ID, Name" style spacing
        String name = p[1].trim();                             // display name
        String password = p[2].trim();                         // password text
        String type = p[3].trim();                             // Student or Admin
        if (type.equalsIgnoreCase("Admin")) {                  // admin row
            return new AdminAccount(id, name, password);       // create the admin subclass
        } else if (type.equalsIgnoreCase("Student")) {         // student row
            return new StudentAccount(id, name, password);     // create the student subclass
        }                                                      // end of type checks
        throw new IllegalArgumentException("Unknown account type '" + type + "'");  // anything else is an error
    }

    //      APPENDING
    public void append(Account account) throws IOException {
        CsvUtil.appendLine(filepath, account.toCsvLine());
    }
}
