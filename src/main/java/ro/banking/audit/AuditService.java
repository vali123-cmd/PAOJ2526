package ro.banking.audit;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


public class AuditService {
    private static final Path FILE = Paths.get("audit.csv");
    private static AuditService instance;

    private AuditService() {
        try {
            if (!Files.exists(FILE)) {
                Files.writeString(FILE, "nume_actiune,timestamp\n", StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            System.err.println("Eroare init audit: " + e.getMessage());
        }
    }

    public static synchronized AuditService getInstance() {
        if (instance == null) instance = new AuditService();
        return instance;
    }

    public synchronized void log(String actionName) {
        String line = actionName + "," + LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) + "\n";
        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(FILE,
                StandardCharsets.UTF_8, StandardOpenOption.APPEND))) {
            pw.print(line);
        } catch (IOException e) {
            System.err.println("Eroare scriere audit: " + e.getMessage());
        }
    }
}
