import java.io.IOException;                    // thrown when the file can't be written
import java.util.LinkedHashMap;                // map that keeps insertion order
import java.util.Map;                          // ID -> Account lookup

public class AccountManager {                  // one shared instance, like BookingManager

    private final Map<String, Account> accounts = new LinkedHashMap<>();  // lower-case ID -> Account
    private final AccountRepository repository;                           // talks to account.csv

    public AccountManager(AccountRepository repository) throws IOException {
        this.repository = repository;                      // store the repository
        for (Account a : repository.loadAll()) {           // load every account at startup
            accounts.put(a.getId().toLowerCase(), a);      // lower-case keys make IDs case-insensitive
        }                                                  // end of loop
        if (accounts.isEmpty()) {                          // nobody could ever log in
            throw new IOException("No valid accounts were loaded from the accounts file");  // stop startup
        }                                                  // end of check
    }                                                      // end of constructor

    // Returns the account if the ID and password match, otherwise null
    public synchronized Account authenticate(String id, String password) {  // synchronized: the map is shared by threads
        Account account = accounts.get(id.trim().toLowerCase());  // look the ID up
        if (account != null && account.passwordMatches(password)) {  // exists AND password correct
            return account;                                // success
        }                                                  // end of check
        return null;                                       // same result for "no such ID" and "wrong password"
    }                                                      // end of authenticate

    // Admin action: create a new student account and save it
    public synchronized void addStudent(String id, String name, String password)
            throws IOException, ValidationException {      // IOException = file problem, ValidationException = user mistake
        if (accounts.containsKey(id.toLowerCase())) {      // IDs must be unique
            throw new ValidationException("An account with ID " + id + " already exists.");  // explain the clash
        }                                                  // end of duplicate check
        Account student = new StudentAccount(id, name, password);  // build the object
        repository.append(student);                        // save to the file first, so a failure is noticed
        accounts.put(id.toLowerCase(), student);           // then make it usable immediately
    }                                                      // end of addStudent
}                                                          // end of the class