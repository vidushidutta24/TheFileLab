import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

// Simple file logger that appends scan history to scan_log.txt
public class FileLogger {
    private static final String LOG_FILE = "scan_log.txt";

    // synchronized so multiple threads can safely write to the same file
    public static synchronized void log(String message) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            pw.println(message);
        } catch (IOException e) {
            // ignore logging errors so main scan never fails
        }
    }
}

