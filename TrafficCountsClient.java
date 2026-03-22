package org.example.traffic_counts;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.example.traffic_counts.models.TrafficSnapshot;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

class TrafficCountsClient {

    private static final String CSV_URL =
            "http://data.mobility.brussels/traffic/api/counts/?request=live";

    public static String queryApi() {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {

            HttpGet request = new HttpGet(CSV_URL);

            try (CloseableHttpResponse response = httpClient.execute(request)) {

                int status = response.getCode();
                if (status != 200) {
                    throw new RuntimeException("HTTP error: " + status);
                }

                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                response.getEntity().getContent(),
                                StandardCharsets.UTF_8))) {

                    String line;
                    boolean header = true;

                    while ((line = reader.readLine()) != null) {
                        if (header) {
                            System.out.println("HEADER: " + line);
                            return line;
                        } else {
                            String[] columns = line.split(",", -1);
                            System.out.println("Row columns: " + columns.length);
                        }
                    }
                }
                EntityUtils.consume(response.getEntity());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    public static void main(String[] args) throws Exception {
        String json = queryApi();
        ObjectMapper mapper = new ObjectMapper();
        TrafficSnapshot snapshot = mapper.readValue(json, TrafficSnapshot.class);

        System.out.println("Sensors:");
        snapshot.data.keySet().forEach(System.out::println);

        String sensor = "MON_TD1";
        Integer count = snapshot.data
                .get(sensor)
                .results
                .timeWindows
                .get("1m")
                .t1
                .count;

        System.out.println("Count for " + sensor + " = " + count);

        int total = snapshot.data.values().stream()
                .mapToInt(s -> {
                    try {
                        return s.results.timeWindows.get("1m").t1.count != null
                                ? s.results.timeWindows.get("1m").t1.count
                                : 0;
                    } catch (Exception e) {
                        return 0;
                    }
                })
                .sum();

        System.out.println("Total traffic count = " + total);
    }
}
