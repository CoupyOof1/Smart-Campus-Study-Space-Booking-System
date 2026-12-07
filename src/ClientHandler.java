import java.io.BufferedReader;            // reads lines from the client
import java.io.IOException;               // thrown when the connection fails
import java.io.InputStreamReader;         // turns socket bytes into characters
import java.io.PrintWriter;               // sends lines to the client
import java.net.Socket;                   // the connection to one client
import java.time.LocalDate;               // booking date type
import java.time.LocalTime;               // start/end time type

public class ClientHandler implements Runnable {   // one handler = one client = one thread

    private final Socket socket;                   // this client's connection
    private final BookingManager manager;          // the ONE shared manager, passed in by the Server

    public ClientHandler(Socket socket, BookingManager manager) {  // constructor receives both objects
        this.socket = socket;                      // store the socket
        this.manager = manager;                    // store the shared manager
    }                                              // end of constructor

    @Override                                      // implementing Runnable.run()
    public void run() {                            // the thread pool calls this
        try (Socket s = socket;                    // auto-close the socket at the end
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));  // incoming text
             PrintWriter out = new PrintWriter(s.getOutputStream(), true)) {                     // outgoing text, auto-flush

            System.out.println("Client connected: " + s.getRemoteSocketAddress());  // server-side log
            out.println("Welcome to the Smart Campus Study-Space Booking System!");  // 1. greeting
            showSpaces(out);                                       // 2. list the rooms so the student can choose

            String studentId = askStudentId(in, out);              // 3. collect and validate each field in turn
            String spaceId = askSpaceId(in, out);                  //    study space
            LocalDate date = askDate(in, out);                     //    booking date

            LocalTime start;                                       // will hold the start time
            LocalTime end;                                         // will hold the end time
            while (true) {                                         // repeat until the pair of times is valid
                start = askTime("Enter start time (HH:mm): ", in, out);  // ask for the start time
                end = askTime("Enter end time (HH:mm): ", in, out);      // ask for the end time
                try {                                              // check the pair together
                    Validator.validateTimeRange(start, end);       // end after start, inside opening hours
                    break;                                         // pair is valid, leave the loop
                } catch (ValidationException e) {                  // pair is invalid
                    out.println("Error: " + e.getMessage());       // explain, then loop to ask both again
                }                                                  // end of try/catch
            }                                                      // end of the while loop

            Booking booking = manager.processBooking(studentId, spaceId, date, start, end);  // 4. confirm or reject and record to CSV

            if (booking.getStatus() == BookingStatus.CONFIRMED) {  // 5. tell the student the outcome
                out.println("Booking CONFIRMED: " + booking.getSpaceID() + " on " + booking.getDate()
                        + " from " + booking.getStartTime() + " to " + booking.getEndTime());  // summary of the booking
            } else {                                               // a clash was found
                out.println("Booking REJECTED: " + booking.getSpaceID()
                        + " is already booked during that period.");  // reason for the rejection
            }                                                      // end of outcome message
            out.println("END:Thank you for using the booking system. Goodbye!");  // 6. tell the client to disconnect

        } catch (IOException e) {                                  // network or CSV-writing failure
            System.out.println("Problem with client: " + e.getMessage());  // log it; the server keeps running
        }                                                          // end of try/catch (resources are closed here)
        System.out.println("Client disconnected.");                // log that this handler has finished
    }                                                              // end of run

    // Sends the list of rooms to the client
    private void showSpaces(PrintWriter out) {                     // helper: only needs the output stream
        out.println("Available study spaces:");                    // heading
        for (StudySpace space : manager.getSpaces()) {             // loop over every room the manager knows
            out.println("  " + space);                             // uses StudySpace.toString() for each room
        }                                                          // end of loop
    }                                                              // end of showSpaces

    // Sends a prompt to the client and returns whatever the client types back
    private String ask(String prompt, BufferedReader in, PrintWriter out) throws IOException {
        out.println("PROMPT:" + prompt);                           // the prefix tells the client to wait for typing
        String answer = in.readLine();                             // wait for the client's reply
        if (answer == null) {                                      // null = the client disconnected mid-booking
            throw new IOException("Client disconnected during booking");  // stop this handler cleanly
        }                                                          // end of null check
        return answer;                                             // hand back the raw text
    }                                                              // end of ask

    // The four methods below repeat the same pattern: ask, validate, re-ask on error
    private String askStudentId(BufferedReader in, PrintWriter out) throws IOException {
        while (true) {                                             // keep asking until the input is valid
            String input = ask("Enter your Student ID: ", in, out);  // send the prompt and read the answer
            try {                                                  // validation can throw
                return Validator.validateStudentID(input);         // valid: return the cleaned ID
            } catch (ValidationException e) {                      // invalid
                out.println("Error: " + e.getMessage());           // explain the problem, then loop and ask again
            }                                                      // end of try/catch
        }                                                          // end of loop
    }                                                              // end of askStudentId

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
            String input = ask("Enter booking date (yyyy-MM-dd): ", in, out);  // prompt shows the expected format
            try {                                                  // validation can throw
                return Validator.validateDate(input);              // valid: a real, non-past date
            } catch (ValidationException e) {                      // bad format or past date
                out.println("Error: " + e.getMessage());           // explain, then ask again
            }                                                      // end of try/catch
        }                                                          // end of loop
    }                                                              // end of askDate

    private LocalTime askTime(String prompt, BufferedReader in, PrintWriter out) throws IOException {
        while (true) {                                             // keep asking until valid
            String input = ask(prompt, in, out);                   // the caller supplies the wording (start or end)
            try {                                                  // validation can throw
                return Validator.validateTime(input);              // valid: a real HH:mm time
            } catch (ValidationException e) {                      // bad format
                out.println("Error: " + e.getMessage());           // explain, then ask again
            }                                                      // end of try/catch
        }                                                          // end of loop
    }                                                              // end of askTime
}                                                                  // end of the class