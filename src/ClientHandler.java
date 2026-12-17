import java.io.BufferedReader;            // reads lines from the client
import java.io.IOException;               // thrown when the connection fails
import java.io.InputStreamReader;         // turns socket bytes into characters
import java.io.PrintWriter;               // sends lines to the client
import java.net.Socket;                   // the connection to one client
import java.time.LocalDate;               // booking date type
import java.time.LocalTime;               // start/end time type

public class ClientHandler implements Runnable {   // one handler = one client = one thread

    private static final int MAX_ATTEMPTS_LOGIN = 3;   // three login tries, then disconnect (static: one value for every handler)

    private final Socket socket;                       // this client's connection
    private final BookingManager manager;              // the ONE shared booking manager
    private final AccountManager accountManager;       // the ONE shared account manager

    public ClientHandler(Socket socket, BookingManager manager, AccountManager accountManager) {  // receives all three objects
        this.socket = socket;                          // store the socket
        this.manager = manager;                        // store the shared booking manager
        this.accountManager = accountManager;          // store the shared account manager
    }                                                  // end of constructor

    @Override                                          // implementing Runnable.run()
    public void run() {                                // the thread pool calls this
        try (Socket s = socket;                        // auto-close the socket at the end
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));  // incoming text
             PrintWriter out = new PrintWriter(s.getOutputStream(), true)) {                     // outgoing text, auto-flush

            System.out.println("Client connected: " + s.getRemoteSocketAddress());  // server-side log
            out.println("Welcome to the Smart Campus Study-Space Booking System!");  // 1. greeting

            Account account = login(in, out);              // 2. who is this? (null if every attempt failed)
            if (account == null) {                         // all login attempts failed
                out.println("END:Too many failed login attempts. Goodbye!");  // tell the client and finish
            } else {                                       // login succeeded
                out.println("Logged in as " + account.getName() + " (" + account.getRole() + ").");  // confirm the identity
                if (account instanceof AdminAccount) {     // 3. admins get a different screen
                    runAdminMenu(in, out);                 //    the admin menu
                } else {                                   //    everyone else is a student
                    runStudentBooking(account, in, out);   //    the booking conversation
                }                                          // end of role check
                out.println("END:Goodbye!");               // 4. always finish cleanly
            }                                              // end of login check

        } catch (IOException e) {                          // network or CSV-writing failure
            System.out.println("Problem with client: " + e.getMessage());  // log it; the server keeps running
        }                                                  // end of try/catch (resources are closed here)
        System.out.println("Client disconnected.");        // log that this handler has finished
    }                                                      // end of run

    // ---------- LOGIN ----------

    // Asks for ID and password with a limited number of attempts; returns null if all fail
    private Account login(BufferedReader in, PrintWriter out) throws IOException {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS_LOGIN; attempt++) {   // limited tries
            String id = ask("Enter your ID: ", in, out);                    // ask for the ID
            String password = ask("Enter your password: ", in, out);        // ask for the password
            Account account = accountManager.authenticate(id, password);    // check both together
            if (account != null) {                                          // success
                return account;                                             // hand back who logged in
            }                                                               // end of success check
            out.println("Error: Invalid ID or password (attempt " + attempt + " of " + MAX_ATTEMPTS_LOGIN + ").");  // same message for either mistake
        }                                                                   // end of loop
        return null;                                                        // too many failures
    }                                                                       // end of login

    // ---------- STUDENT SCREEN ----------

    // The booking conversation from before, using the logged-in student's ID
    private void runStudentBooking(Account account, BufferedReader in, PrintWriter out) throws IOException {
        showSpaces(out);                                   // list the rooms so the student can choose
        String spaceId = askSpaceId(in, out);              // study space
        LocalDate date = askDate(in, out);                 // booking date

        LocalTime start;                                   // will hold the start time
        LocalTime end;                                     // will hold the end time
        while (true) {                                     // repeat until the pair of times is valid
            start = askTime("Enter start time (HH:mm): ", in, out);  // ask for the start time
            end = askTime("Enter end time (HH:mm): ", in, out);      // ask for the end time
            try {                                          // check the pair together
                Validator.validateTimeRange(start, end);   // end after start, inside opening hours
                break;                                     // pair is valid, leave the loop
            } catch (ValidationException e) {              // pair is invalid
                out.println("Error: " + e.getMessage());   // explain, then ask both again
            }                                              // end of try/catch
        }                                                  // end of the while loop

        Booking booking = manager.processBooking(account.getId(), spaceId, date, start, end);  // the ID comes from the login

        if (booking.getStatus() == BookingStatus.CONFIRMED) {      // tell the student the outcome
            out.println("Booking CONFIRMED: " + booking.getSpaceID() + " on " + booking.getDate()
                    + " from " + booking.getStartTime() + " to " + booking.getEndTime());  // summary
        } else {                                                   // a clash was found
            out.println("Booking REJECTED: " + booking.getSpaceID()
                    + " is already booked during that period.");   // reason
        }                                                          // end of outcome message
    }                                                              // end of runStudentBooking

    // ---------- ADMIN SCREEN ----------

    // A menu that repeats until the admin logs out
    private void runAdminMenu(BufferedReader in, PrintWriter out) throws IOException {
        boolean running = true;                            // loop flag
        while (running) {                                  // keep showing the menu
            out.println("");                               // blank line for readability
            out.println("----Admin menu----");             // heading
            out.println("1. Add a student account");       // option 1
            out.println("2. Add a study space");           // option 2
            out.println("3. View study spaces");           // option 3
            out.println("4. Log out");                     // option 4
            String choice = ask("Choose an option (1-4): ", in, out).trim();  // read the choice
            switch (choice) {                              // act on it
                case "1": addStudentAccount(in, out); break;   // register a student
                case "2": addStudySpace(in, out); break;       // add a room
                case "3": showSpaces(out); break;              // list the rooms
                case "4": running = false; break;              // leave the loop
                default: out.println("Error: please enter 1, 2, 3 or 4.");  // invalid choice
            }                                              // end of switch
        }                                                  // end of loop
    }                                                      // end of runAdminMenu

    private void addStudentAccount(BufferedReader in, PrintWriter out) throws IOException {
        String id = askValid("New student ID: ", in, out, Validator::validateStudentID);      // validated ID
        String name = askValid("Student's name: ", in, out, Validator::validateName);          // validated name
        String password = askValid("Temporary password: ", in, out, Validator::validatePassword);  // validated password
        try {                                              // saving can fail
            accountManager.addStudent(id, name, password); // saves to account.csv
            out.println("Student account created for " + name + " (" + id + ").");  // confirm
        } catch (ValidationException e) {                  // e.g. the ID already exists
            out.println("Error: " + e.getMessage());       // explain
        } catch (IOException e) {                          // file problem
            out.println("Error: the account could not be saved.");  // tell the admin
            System.out.println("Could not save account: " + e.getMessage());  // log for the server operator
        }                                                  // end of try/catch
    }                                                      // end of addStudentAccount

    private void addStudySpace(BufferedReader in, PrintWriter out) throws IOException {
        String id = askValid("New space ID: ", in, out, Validator::validateNewSpaceId);         // validated ID
        String name = askValid("Space name: ", in, out, Validator::validateSpaceName);          // validated name
        int capacity = askValid("Capacity (1-50): ", in, out, Validator::validateCapacity);     // validated number
        String type = askValid("Type (QUIET or GROUP): ", in, out, Validator::validateSpaceType);  // validated type
        try {                                              // saving can fail
            StudySpace space = manager.addSpace(id, name, capacity, type);  // saves to studyspace.csv
            out.println("Study space added: " + space);    // confirm
        } catch (ValidationException e) {                  // e.g. the ID already exists
            out.println("Error: " + e.getMessage());       // explain
        } catch (IOException e) {                          // file problem
            out.println("Error: the study space could not be saved.");  // tell the admin
            System.out.println("Could not save study space: " + e.getMessage());  // log
        }                                                  // end of try/catch
    }                                                      // end of addStudySpace

    // ---------- SHARED HELPERS ----------

    // Sends the list of rooms to the client
    private void showSpaces(PrintWriter out) {             // helper: only needs the output stream
        out.println("Available study spaces:");            // heading
        for (StudySpace space : manager.getSpaces()) {     // loop over every room the manager knows
            out.println("  " + space);                     // uses StudySpace.toString()
        }                                                  // end of loop
    }                                                      // end of showSpaces

    // Sends a prompt to the client and returns whatever the client types back
    private String ask(String prompt, BufferedReader in, PrintWriter out) throws IOException {
        out.println("PROMPT:" + prompt);                   // the prefix tells the client to wait for typing
        String answer = in.readLine();                     // wait for the client's reply
        if (answer == null) {                              // null = the client disconnected
            throw new IOException("Client disconnected");  // stop this handler cleanly
        }                                                  // end of null check
        return answer;                                     // hand back the raw text
    }                                                      // end of ask

    // "Take text, return a validated value, or throw ValidationException"
    private interface InputCheck<T> {                      // a small functional interface
        T check(String input) throws ValidationException;  // implemented by Validator methods
    }                                                      // end of interface

    // Generic ask-validate-re-ask loop: the caller passes in which Validator method to use
    private <T> T askValid(String prompt, BufferedReader in, PrintWriter out, InputCheck<T> check) throws IOException {
        while (true) {                                     // repeat until valid
            String input = ask(prompt, in, out);           // prompt and read
            try {                                          // validation can throw
                return check.check(input);                 // run the supplied Validator method
            } catch (ValidationException e) {              // invalid input
                out.println("Error: " + e.getMessage());   // explain, then ask again
            }                                              // end of try/catch
        }                                                  // end of loop
    }                                                      // end of askValid

    // The three methods below use the same pattern, written out the long way
    private String askSpaceId(BufferedReader in, PrintWriter out) throws IOException {
        while (true) {                                             // keep asking until valid
            String input = ask("Enter Study Space ID: ", in, out); // prompt and read
            try {                                                  // validation can throw
                return Validator.validateSpaceID(input, manager);  // valid: the room exists
            } catch (ValidationException e) {                      // unknown or empty
                out.println("Error: " + e.getMessage());           // explain, then ask again
            }                                                      // end of try/catch
        }                                                          // end of loop
    }                                                              // end of askSpaceId

    private LocalDate askDate(BufferedReader in, PrintWriter out) throws IOException {
        while (true) {                                             // keep asking until valid
            String input = ask("Enter booking date (yyyy-MM-dd): ", in, out);  // prompt shows the format
            try {                                                  // validation can throw
                return Validator.validateDate(input);              // valid: a real, non-past date
            } catch (ValidationException e) {                      // bad format or past date
                out.println("Error: " + e.getMessage());           // explain, then ask again
            }                                                      // end of try/catch
        }                                                          // end of loop
    }                                                              // end of askDate

    private LocalTime askTime(String prompt, BufferedReader in, PrintWriter out) throws IOException {
        while (true) {                                             // keep asking until valid
            String input = ask(prompt, in, out);                   // the caller supplies the wording
            try {                                                  // validation can throw
                return Validator.validateTime(input);              // valid: a real HH:mm time
            } catch (ValidationException e) {                      // bad format
                out.println("Error: " + e.getMessage());           // explain, then ask again
            }                                                      // end of try/catch
        }                                                          // end of loop
    }                                                              // end of askTime
}                                                                  // end of the class