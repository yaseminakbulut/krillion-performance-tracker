import java.time.LocalDate;

// One prompt's result from a Krillion daily dive. A full dive is seven of these
// that share a date, which keeps the CSV to one simple row per prompt.
public class DiveResult {
    private final LocalDate date;
    private final int promptNumber;
    private final String category;
    private final int points;

    public DiveResult(LocalDate date, int promptNumber, String category, int points) {
        this.date = date;
        this.promptNumber = promptNumber;
        this.category = category;
        this.points = points;
    }

    public LocalDate getDate() {
        return date;
    }

    public int getPromptNumber() {
        return promptNumber;
    }

    public String getCategory() {
        return category;
    }

    public int getPoints() {
        return points;
    }

    // Column order must match the header in data/results.csv.
    public String toCsvLine() {
        return date + "," + promptNumber + "," + category + "," + points;
    }
}
