package gmklosinski.githubuseractivity;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

public class Report {
    final int HALF_YEAR_WEEKS = 27;
    final int WEEKS_ACCOUNTED = HALF_YEAR_WEEKS;
    List<Integer> weekAgoPushes;
    Optional<Integer> lastWeekRegistered;

    public Report(String activityJSON, int maxEvents)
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

    private static long getWeeksElapsed(JsonNode event,
                                        LocalDate now) {
        final int DATE_STRING_LENGTH = 10;

        String dateString = event.get("created_at").asText()
                .substring(0, DATE_STRING_LENGTH);

        LocalDate date = LocalDate.parse(dateString);

        long weeksElapsed = ChronoUnit.WEEKS.between(
                date,
                now
        );

        return weeksElapsed;
    }

    public void printWeeks() {
        if (lastWeekRegistered.isEmpty()
                || weekAgoPushes.isEmpty()) {
            System.out.println("No pushes registered.");
            return;
        }

        int[] weekPushCount = new int[WEEKS_ACCOUNTED];

        for (int week : weekAgoPushes) {
            weekPushCount[week]++;
        }

        int week;

        for (
                week = 0;
                week <= lastWeekRegistered.get();
                week++
        ) {
            System.out.print(weekPushCount[week]);
        }

        for (; week < WEEKS_ACCOUNTED; week++) {
            System.out.print("?");
        }
    }
}
