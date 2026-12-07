package clinic.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.SQLException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Multithreaded clinic server.
 *
 * Listens for client connections and gives each client its own thread
 * (a ClientHandler running in a thread pool), so many patients can use
 * the schedule at the same time. If one client disconnects, the others
 * keep working.
 *
 * Run from the repository root:  java clinic.server.ClinicServer [port]
 */
public class ClinicServer {

    public static final int DEFAULT_PORT = 5000;
    public static final String DATABASE_URL = "jdbc:sqlite:database/clinic.db";

    private final int port;
    private final ExecutorService clientThreads = Executors.newCachedThreadPool();
    private final AtomicInteger clientCounter = new AtomicInteger();

    public ClinicServer(int port) {
        this.port = port;
    }

    public void start() throws IOException, SQLException {
        DatabaseSetup.createIfMissing();

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Clinic server listening on port " + port);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                int clientNumber = clientCounter.incrementAndGet();
                System.out.println("Client " + clientNumber + " connected from "
                        + clientSocket.getRemoteSocketAddress());
                clientThreads.execute(new ClientHandler(clientSocket, clientNumber));
            }
        } finally {
            clientThreads.shutdown();
        }
    }

    public static void main(String[] args) throws IOException, SQLException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        new ClinicServer(port).start();
    }
}
