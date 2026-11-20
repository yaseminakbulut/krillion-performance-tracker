import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

// Reads and writes dive results in the CSV file.
public class ResultStore {
    private static final String HEADER = "date,prompt_number,category,points";

    private final Path path;

    public ResultStore(Path path) {
        this.path = path;
    }

    public ArrayList<DiveResult> loadAll() throws IOException {
        ArrayList<DiveResult> results = new ArrayList<>();
        // A missing file just means nothing has been logged yet, not an error.
        if (!Files.exists(path)) {
            return results;
        }

        List<String> lines = Files.readAllLines(path);
        // Start at 1 to skip the header row.
        for (int lineNumber = 1; lineNumber < lines.size(); lineNumber++) {
            String line = lines.get(lineNumber).trim();
            if (line.isEmpty()) {
                continue;
            }
            DiveResult result = parseLine(line);
            if (result == null) {
                // Skip one bad row instead of refusing to load the whole history,
                // since the file can be edited by hand.
                System.out.println("Warning: skipping unreadable line " + (lineNumber + 1) + ": " + line);
            } else {
                results.add(result);
            }
        }
        return results;
    }

    public void save(DiveResult result) throws IOException {
        // Recreate the header if the file was deleted, so the first line is never data.
        if (!Files.exists(path)) {
            Files.createDirectories(path.toAbsolutePath().getParent());
            Files.writeString(path, HEADER + "\n");
        }
        Files.writeString(path, result.toCsvLine() + "\n", StandardOpenOption.APPEND);
    }

    // Returns null when the line is not a valid row, so the caller decides what to do.
    private DiveResult parseLine(String line) {
        String[] parts = line.split(",");
        if (parts.length != 4) {
            return null;
        }
        try {
            LocalDate date = LocalDate.parse(parts[0].trim());
            int promptNumber = Integer.parseInt(parts[1].trim());
            String category = parts[2].trim();
            int points = Integer.parseInt(parts[3].trim());
            return new DiveResult(date, promptNumber, category, points);
        } catch (DateTimeParseException | NumberFormatException e) {
            return null;
        }
    }
}
