package clinic.server;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Creates database/clinic.db from schema.sql and seed.sql the first time the
 * server starts, so nobody has to install the sqlite3 command-line tool.
 * If the database already exists it is left alone, so bookings survive restarts.
 */
public class DatabaseSetup {

    private static final Path DATABASE_FILE = Path.of("database", "clinic.db");
    private static final Path SCHEMA_FILE = Path.of("database", "schema.sql");
    private static final Path SEED_FILE = Path.of("database", "seed.sql");

    public static void createIfMissing() throws IOException, SQLException {
        if (Files.exists(DATABASE_FILE)) {
            System.out.println("Using existing database " + DATABASE_FILE);
            return;
        }

        System.out.println("Creating " + DATABASE_FILE + " from schema.sql and seed.sql");
        try (Connection db = DriverManager.getConnection(ClinicServer.DATABASE_URL);
             Statement sql = db.createStatement()) {
            runScript(sql, SCHEMA_FILE);
            runScript(sql, SEED_FILE);
        }
    }

    private static void runScript(Statement sql, Path file) throws IOException, SQLException {
        for (String command : Files.readString(file).split(";")) {
            if (!command.isBlank()) {
                sql.execute(command);
            }
        }
    }
}
