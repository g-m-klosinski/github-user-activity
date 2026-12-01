package gmklosinski.githubuseractivity;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Reports push events in graphical form
 */
public class Reporter {
    final int HALF_YEAR_WEEKS = 27;
    final int WEEKS_ACCOUNTED = HALF_YEAR_WEEKS;
    List<Integer> weekAgoPushes;
    Optional<Integer> lastWeekRegistered;

    /**
     * Collects push events
     * 
     * @param activityJSON A GitHub user activity
     * @param maxEvents    Number of activity items requested
     *                     from API
     * @throws JsonProcessingException
     */
    public Reporter(String activityJSON, int maxEvents)
            throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode tree = mapper.readTree(activityJSON);
        Iterator<JsonNode> eventIterator = tree.values();

        lastWeekRegistered = Optional.empty();
        weekAgoPushes = new ArrayList<>(maxEvents);

        LocalDate now = LocalDate.now();

        while (eventIterator.hasNext()) {
            JsonNode event = eventIterator.next();

            long weeksElapsed = getWeeksElapsed(event, now);

            if (weeksElapsed >= WEEKS_ACCOUNTED) {
                break;
            }

            lastWeekRegistered = Optional.of((int) weeksElapsed);

            if (event.get("type").asText().equals("PushEvent")) {
                weekAgoPushes.add((int) weeksElapsed);
            }
        }
    }

    /**
     * Computes time in weeks elapsed from the event Report
     * 
     * @param event An entry from activity list
     * @param now   Current date
     * @return Number of weeks elapsed
     */
    private static long getWeeksElapsed(JsonNode event,
            LocalDate now) {
        final int DATE_STRING_LENGTH = 10;

        String dateString = event.get("created_at").asText()
                .substring(0, DATE_STRING_LENGTH);

        LocalDate date = LocalDate.parse(dateString);

        long weeksElapsed = ChronoUnit.WEEKS.between(
                date,
                now);

        return weeksElapsed;
    }

    /**
     * Displays a chart of number of pushes per each week.
     *
     * If a week is beyond the last retrieved activity,
     * it is considered as unknown and displayed as "?".
     *
     * Example
     * -------
     * For `weekAgoPushes` being [0, 0, 0, 1, 3, 3]
     * and `lastWeekRegistered` being 5, we obtain:
     * 310200?????????????????????
     *
     * @return A chart being a single string or
     *         "No pushes registered." message
     */
    public String weekChart() {
        if (lastWeekRegistered.isEmpty()
                || weekAgoPushes.isEmpty()) {
            return "No pushes registered.";
        }

        int lastWeek = lastWeekRegistered.get();

        int[] weekPushCount = new int[lastWeek + 1];

        for (int week : weekAgoPushes) {
            weekPushCount[week]++;
        }

        StringBuffer chart = new StringBuffer();

        chart.append(
                Arrays.stream(weekPushCount)
                        .mapToObj(Integer::toString)
                        .collect(Collectors.joining()));

        chart.append(
                "?".repeat(WEEKS_ACCOUNTED - lastWeek));

        return chart.toString();
    }
}
