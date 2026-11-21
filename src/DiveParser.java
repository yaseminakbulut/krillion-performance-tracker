import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

// Turns one typed line like "geography:60 science:10 ..." into a full day's results.
public class DiveParser {
    public static final int PROMPTS_PER_DIVE = 7;

    // Krillion's scoring tiers, plus 0 for a wrong or missing answer.
    private static final Set<Integer> VALID_POINTS = Set.of(0, 10, 30, 60, 85, 100);

    // Throws IllegalArgumentException with a message the user can act on. The menu
    // shows it and asks again, so a half-typed dive is never saved.
    public static List<DiveResult> parseDive(LocalDate date, String line) {
        String[] entries = line.trim().split("\\s+");
        if (entries.length != PROMPTS_PER_DIVE) {
            throw new IllegalArgumentException(
                    "Expected " + PROMPTS_PER_DIVE + " results but got " + entries.length + ".");
        }

        List<DiveResult> dive = new ArrayList<>();
        for (int index = 0; index < entries.length; index++) {
            dive.add(parseEntry(date, index + 1, entries[index]));
        }
        return dive;
    }

    private static DiveResult parseEntry(LocalDate date, int promptNumber, String entry) {
        String[] parts = entry.split(":");
        if (parts.length != 2) {
            throw new IllegalArgumentException(
                    "Result " + promptNumber + " (" + entry + ") should look like category:points.");
        }

        // Lowercase so "Geography" and "geography" count as one category in the stats.
        String category = parts[0].toLowerCase();
        // Letters and hyphens only, which also keeps commas out of the CSV file.
        if (!category.matches("[a-z]+(-[a-z]+)*")) {
            throw new IllegalArgumentException(
                    "Category in result " + promptNumber + " should be letters, like pop-culture.");
        }

        int points;
        try {
            points = Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Points in result " + promptNumber + " should be a number.");
        }
        if (!VALID_POINTS.contains(points)) {
            throw new IllegalArgumentException(
                    "Points in result " + promptNumber + " must be 0, 10, 30, 60, 85 or 100.");
        }
        return new DiveResult(date, promptNumber, category, points);
    }
}
