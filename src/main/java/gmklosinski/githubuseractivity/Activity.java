package gmklosinski.githubuseractivity;

import com.fasterxml.jackson.core.JsonProcessingException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class Activity {
    private final String username;
    private final int maxEvents = 100;
    private String activityString;

    public Activity(String[] args) {
        if (args.length != 1) {
            throw new IllegalArgumentException(
                    "Usage: Githubuseractivity <username>"
            );
        }

        username = args[0];

        System.out.println("activity viewer created");
    }

    void fetch() throws IOException, InterruptedException {
        System.out.println("fetch invoked");
        final String urlPattern =
                "https://api.github.com/users/%s/events/public?per_page=%d";

        final String urlText = String.format(
                urlPattern,
                username,
                maxEvents
        );

        HttpClient client = HttpClient.newHttpClient();

        final HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(urlText))
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        activityString = response.body();
    }

    void prettyPrint() throws JsonProcessingException {
        System.out.println("printing invoked");

        Report report = new Report(
                activityString,
                maxEvents
        );

        report.printWeeks();
    }
}
