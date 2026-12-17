import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

//      SERVER CLASS
public class Server {
    private static final int MAX_CLIENTS = 4; // Max number of clients

    //      (ENTRY POINT)
    public static void main(String[] args) {

        ExecutorService pool = Executors.newFixedThreadPool(MAX_CLIENTS); // 4 threads

        if (args.length != 1) {
            System.out.println("Usage: Server <port>"); //  Telling user how to run it
            return;
        }

        int port;                      // Holding port number
        BookingManager manager;        // Shared manager
        AccountManager accountManager; // Shared account manager
        try {
            port = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            System.out.println("Error: Port Number missing."); // Friendly error display
            return;
        }

        try {
            manager = new BookingManager(new BookingRepository("bookings.csv"), new SpaceRepository("src/studyspace.csv"));
            accountManager = new AccountManager(new AccountRepository("src/account.csv"));
        } catch (IOException e) {
            System.out.println("Could not start the system: " + e.getMessage());
            return;
        }

        if (port < 1024 || port > 65535) {
            System.out.println("Error: PORT must be between: 1024-65535");
            return;
        }

        // Opening the listening socket.
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server: listening on port: "+port); // Informing user that server is ready.
            while (true) {
                Socket socket = serverSocket.accept();
                pool.execute(new ClientHandler(socket, manager, accountManager));
            }
        } catch (IOException e) {
            System.out.println("Error: Server error"+e.getMessage());
        } finally {
            pool.shutdown();
        }

    }
}