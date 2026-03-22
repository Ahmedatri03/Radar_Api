package org.example.client;

import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.EntityUtils;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class TrafficCountsClient {

    private static final String API_URL =
            "http://data.mobility.brussels/traffic/api/counts/?request=live";

    public static String queryApi() {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {

            HttpGet request = new HttpGet(API_URL);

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
                            return line;
                        } else {
                            String[] columns = line.split(",", -1);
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
}
