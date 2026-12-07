import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ConnectException;
import java.net.Socket;
import java.util.Scanner;

public class Client {

    //      ENTRY POINT
    public static void main(String[] args) {

        if (args.length != 2) {
            System.out.println("Usage: java Client <host> <port>");  // show how to run it
            return;
        }

        String host = args[0];// first argument: the server's address (e.g. localhost)
        int port; // hold the port number
        try {
            port = Integer.parseInt(args[1]); // second argument: convert the port text into an int
        } catch (NumberFormatException e) {
            System.out.println("Error: port must be a number."); // tell the user what went wrong
            return;
        }

        try (Socket socket = new Socket(host, port);              // connect to the server; auto-closed at the end
             BufferedReader in = new BufferedReader(              // reader for messages from the server
                     new InputStreamReader(socket.getInputStream()));  // raw bytes coming from the server
             PrintWriter out = new PrintWriter(                   // writer for messages to the server
                     socket.getOutputStream(), true);             // true = auto-flush after each println
             Scanner scanner = new Scanner(System.in)) {          // reads keyboard input from the terminal

            boolean finished = false;                              // becomes true when the server says END
            String line;                                           // holds each line from the server
            while ((line = in.readLine()) != null) {               // keep reading until the server closes the connection
                if (line.startsWith("PROMPT:")) {                  // the server wants an answer
                    System.out.print(line.substring(7));           // show the prompt text (7 = length of "PROMPT:"), no newline
                    out.println(scanner.nextLine());               // read the user's typing and send it to the server
                } else if (line.startsWith("END:")) {              // the server is finished with us
                    System.out.println(line.substring(4));         // show the farewell (4 = length of "END:")
                    finished = true;                               // remember we ended properly
                    break;                                         // leave the loop; try-with-resources closes the socket
                } else {                                           // an ordinary message
                    System.out.println(line);                      // just display it
                }                                                  // end of the if chain
            }                                                      // end of the while loop
            if (!finished) {                                       // the loop ended without an END message
                System.out.println("Server closed the connection unexpectedly.");  // tell the user
            }                                                      // end of the check
            /*System.out.println(in.readLine());                    // the server speaks first, so print its greeting

            while (true) {                                        // keep talking until we choose to stop
                System.out.print("> ");                           // show an input prompt (print, not println: stays on the line)
                String input = scanner.nextLine();                // wait for the user to type a line and press Enter
                out.println(input);                               // send that line to the server

                String reply = in.readLine();                     // wait for the server's response
                if (reply == null) {                              // null means the server closed the connection
                    System.out.println("Server closed the connection.");  // tell the user
                    break;                                        // leave the loop
                }                                                 // end of the null check
                System.out.println("Server: " + reply);           // show the server's reply

                if (input.equalsIgnoreCase("exit")) { // did the user ask to quit?
                    break;                                        // leave the loop; try-with-resources closes the socket
                }                                                 // end of the exit check
            }*/

        } catch (ConnectException e) {
            System.out.println("Could not connect. Is the server running on " + host + ":" + port + "?"); // helpful message
        } catch (IOException e) {
            System.out.println("Communication error: " + e.getMessage()); // report it
        }
    }
}