import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Calculations behind the reports. Kept apart from the menu so the math is easy to test.
public class Stats {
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
}
