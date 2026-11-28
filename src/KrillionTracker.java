import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;

// Entry point. Loads saved results, then runs the menu from the project flowchart.
public class KrillionTracker {
    private static final Path DEFAULT_DATA_FILE = Path.of("data", "results.csv");
    private static final int WEAKEST_TO_SHOW = 3;

    private final ResultStore store;
    private final Scanner input = new Scanner(System.in);
    private ArrayList<DiveResult> results;

    public KrillionTracker(Path dataFile) {
        this.store = new ResultStore(dataFile);
    }

    // An optional argument picks a different CSV, which is how the sample data is demoed.
    public static void main(String[] args) {
        Path dataFile = args.length > 0 ? Path.of(args[0]) : DEFAULT_DATA_FILE;
        try {
            new KrillionTracker(dataFile).run();
        } catch (IOException e) {
            System.out.println("Could not read or write " + dataFile + ": " + e.getMessage());
        }
    }

    private void run() throws IOException {
        results = store.loadAll();
        long diveCount = countDives();
        System.out.println("Krillion Tracker loaded " + diveCount + (diveCount == 1 ? " dive." : " dives."));

        while (true) {
            System.out.println();
            System.out.println("1) Add a daily dive");
            System.out.println("2) View past dives");
            System.out.println("3) View performance report");
            System.out.println("0) Exit");
            String choice = readLine("Choose an option: ");

            if (choice == null || choice.equals("0")) {
                System.out.println("Goodbye!");
                return;
            } else if (choice.equals("1")) {
                addDive();
            } else if (choice.equals("2")) {
                showPastDives();
            } else if (choice.equals("3")) {
                showReport();
            } else {
                System.out.println("Please choose one of the options above.");
            }
        }
    }

    private void addDive() throws IOException {
        LocalDate date = askForDate();
        if (date == null) {
            return;
        }

        // Keep asking until the whole line is valid, matching the flowchart's "Valid input?" loop.
        while (true) {
            System.out.println("Enter " + DiveParser.PROMPTS_PER_DIVE
                    + " results as category:points, separated by spaces. Leave blank to cancel.");
            String line = readLine("> ");
            if (line == null || line.isBlank()) {
                System.out.println("Cancelled. Nothing was saved.");
                return;
            }

            try {
                List<DiveResult> dive = DiveParser.parseDive(date, line);
                for (DiveResult result : dive) {
                    store.save(result);
                }
                results = store.loadAll();
                System.out.println("Saved your dive for " + date + ".");
                return;
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }

    private void showPastDives() {
        if (results.isEmpty()) {
            System.out.println("No dives saved yet. Choose 1 to add one.");
            return;
        }
        for (Map.Entry<LocalDate, List<DiveResult>> dive : Stats.groupByDate(results).entrySet()) {
            System.out.println();
            System.out.println(dive.getKey() + "  total " + Stats.total(dive.getValue()));
            for (DiveResult result : dive.getValue()) {
                System.out.printf("  %d. %-14s %3d%n",
                        result.getPromptNumber(), result.getCategory(), result.getPoints());
            }
        }
    }

    private void showReport() {
        if (results.isEmpty()) {
            System.out.println("No dives saved yet. Choose 1 to add one.");
            return;
        }
        TreeMap<LocalDate, List<DiveResult>> dives = Stats.groupByDate(results);
        System.out.println();
        System.out.println("Performance report (" + dives.size() + (dives.size() == 1 ? " dive)" : " dives)"));
        System.out.println();
        System.out.println("Daily totals:");
        for (Map.Entry<LocalDate, List<DiveResult>> dive : dives.entrySet()) {
            System.out.printf("  %s  %3d%n", dive.getKey(), Stats.total(dive.getValue()));
        }

        LocalDate best = Stats.bestDive(dives);
        System.out.printf("Average daily total: %.1f%n", Stats.averageTotal(dives));
        System.out.println("Best dive: " + best + " with " + Stats.total(dives.get(best)) + " points");
        System.out.println("Current streak: "
                + days(Stats.currentStreak(dives.keySet(), LocalDate.now())));
        System.out.println("Longest streak: " + days(Stats.longestStreak(dives.navigableKeySet())));

        List<Stats.CategoryStat> categories = Stats.categoryStats(results);
        System.out.println();
        System.out.println("Average points per question by category:");
        for (Stats.CategoryStat stat : categories) {
            System.out.printf("  %-14s %5.1f  (%d questions)%n",
                    stat.category(), stat.averagePoints(), stat.questions());
        }

        List<Stats.CategoryStat> weakest = Stats.weakestCategories(categories, WEAKEST_TO_SHOW);
        System.out.println();
        if (weakest.isEmpty()) {
            System.out.println("Not enough data to rank categories yet. Each needs at least "
                    + Stats.MIN_QUESTIONS_TO_RANK + " questions.");
        } else {
            System.out.println("Weakest categories, worth practicing:");
            for (int rank = 0; rank < weakest.size(); rank++) {
                Stats.CategoryStat stat = weakest.get(rank);
                System.out.printf("  %d. %s (%.1f points per question)%n",
                        rank + 1, stat.category(), stat.averagePoints());
            }
        }
    }

    // Returns null when the user should go back to the menu instead of entering results.
    private LocalDate askForDate() {
        while (true) {
            String text = readLine("Date of the dive (YYYY-MM-DD, blank for today): ");
            if (text == null) {
                return null;
            }

            LocalDate date;
            try {
                date = text.isBlank() ? LocalDate.now() : LocalDate.parse(text.trim());
            } catch (DateTimeParseException e) {
                System.out.println("That is not a valid date. Use the form 2026-11-29.");
                continue;
            }

            if (date.isAfter(LocalDate.now())) {
                System.out.println("That date is in the future.");
            } else if (hasDiveOn(date)) {
                // Krillion has one dive per day, so a second one would double count that day.
                System.out.println("A dive for " + date + " is already saved.");
                return null;
            } else {
                return date;
            }
        }
    }

    private static String days(int count) {
        return count + (count == 1 ? " day" : " days");
    }

    private boolean hasDiveOn(LocalDate date) {
        return results.stream().anyMatch(result -> result.getDate().equals(date));
    }

    private long countDives() {
        return results.stream().map(DiveResult::getDate).distinct().count();
    }

    // Returns null at end of input (Ctrl+D), which the callers treat as "go back".
    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!input.hasNextLine()) {
            System.out.println();
            return null;
        }
        return input.nextLine().trim();
    }
}
