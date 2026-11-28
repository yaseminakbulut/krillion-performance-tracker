import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeMap;

// Calculations behind the reports. Kept apart from the menu so the math is easy to test.
public class Stats {
    // With fewer questions than this, one unlucky prompt can make a category look
    // weakest, so those categories are shown but not ranked.
    public static final int MIN_QUESTIONS_TO_RANK = 3;

    public record CategoryStat(String category, int questions, double averagePoints) {
    }

    private Stats() {
    }

    // TreeMap keeps the dates sorted, so every report reads from oldest to newest dive.
    public static TreeMap<LocalDate, List<DiveResult>> groupByDate(List<DiveResult> results) {
        TreeMap<LocalDate, List<DiveResult>> dives = new TreeMap<>();
        for (DiveResult result : results) {
            dives.computeIfAbsent(result.getDate(), date -> new ArrayList<>()).add(result);
        }
        return dives;
    }

    public static int total(List<DiveResult> dive) {
        int sum = 0;
        for (DiveResult result : dive) {
            sum += result.getPoints();
        }
        return sum;
    }

    // Averages whole dives rather than single prompts, so the number matches the daily
    // score Krillion shows at the end of a dive.
    public static double averageTotal(Map<LocalDate, List<DiveResult>> dives) {
        if (dives.isEmpty()) {
            return 0;
        }
        int sum = 0;
        for (List<DiveResult> dive : dives.values()) {
            sum += total(dive);
        }
        return (double) sum / dives.size();
    }

    // Returns the date of the highest-scoring dive. The earliest date wins a tie.
    public static LocalDate bestDive(Map<LocalDate, List<DiveResult>> dives) {
        LocalDate best = null;
        int bestTotal = -1;
        for (Map.Entry<LocalDate, List<DiveResult>> dive : dives.entrySet()) {
            int diveTotal = total(dive.getValue());
            if (diveTotal > bestTotal) {
                best = dive.getKey();
                bestTotal = diveTotal;
            }
        }
        return best;
    }

    // Averages points per question rather than per dive, so a category that appears
    // often is not ranked higher just because it shows up more.
    public static List<CategoryStat> categoryStats(List<DiveResult> results) {
        TreeMap<String, int[]> pointsAndCounts = new TreeMap<>();
        for (DiveResult result : results) {
            int[] totals = pointsAndCounts.computeIfAbsent(result.getCategory(), category -> new int[2]);
            totals[0] += result.getPoints();
            totals[1]++;
        }

        List<CategoryStat> stats = new ArrayList<>();
        for (Map.Entry<String, int[]> entry : pointsAndCounts.entrySet()) {
            int points = entry.getValue()[0];
            int questions = entry.getValue()[1];
            stats.add(new CategoryStat(entry.getKey(), questions, (double) points / questions));
        }
        return stats;
    }

    public static List<CategoryStat> weakestCategories(List<CategoryStat> stats, int count) {
        return stats.stream()
                .filter(stat -> stat.questions() >= MIN_QUESTIONS_TO_RANK)
                .sorted(Comparator.comparingDouble(CategoryStat::averagePoints))
                .limit(count)
                .toList();
    }

    // Counts consecutive dive days back from today. A missing dive today does not end
    // the streak yet, because the day is not over, so counting starts from yesterday.
    public static int currentStreak(Set<LocalDate> diveDates, LocalDate today) {
        LocalDate day = diveDates.contains(today) ? today : today.minusDays(1);
        int streak = 0;
        while (diveDates.contains(day)) {
            streak++;
            day = day.minusDays(1);
        }
        return streak;
    }

    // Takes a sorted set so one pass in date order can spot each run of consecutive days.
    public static int longestStreak(SortedSet<LocalDate> diveDates) {
        int longest = 0;
        int run = 0;
        LocalDate previous = null;
        for (LocalDate date : diveDates) {
            boolean continuesRun = previous != null && previous.plusDays(1).equals(date);
            run = continuesRun ? run + 1 : 1;
            longest = Math.max(longest, run);
            previous = date;
        }
        return longest;
    }
}
