import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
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
}
