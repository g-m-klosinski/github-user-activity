package gmklosinski.githubuseractivity;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;

import static org.junit.jupiter.api.Assertions.*;

class ReporterTest {
    /**
     * Asserts an empty activity list results in a message
     * instead of the chart
     */
    @Test
    void weekChartHandlesNoActivity() throws JsonProcessingException {
        Reporter reporter = new Reporter("[]", 10);

        String chart = reporter.weekChart();

        String messsage = "No pushes registered.";
        assertEquals(messsage, chart);
    }
}