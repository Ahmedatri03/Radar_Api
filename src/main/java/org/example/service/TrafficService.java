package org.example.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.client.TrafficCountsClient;
import org.example.model.SensorData;
import org.example.model.TrafficSnapshot;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class TrafficService {

    private static final String TIME_WINDOW = "1m";
    private final ObjectMapper objectMapper = new ObjectMapper();

    public TrafficSnapshot getSnapshot() {
        try {
            String json = TrafficCountsClient.queryApi();
            if (json == null || json.isBlank()) {
                return null;
            }
            return objectMapper.readValue(json, TrafficSnapshot.class);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public int getTotalCount() {
        TrafficSnapshot snapshot = getSnapshot();
        if (snapshot == null || snapshot.data == null) {
            return 0;
        }
        return snapshot.data.values().stream()
                .mapToInt(this::getCountForSensorData)
                .sum();
    }

    public List<String> getSensorNames() {
        TrafficSnapshot snapshot = getSnapshot();
        if (snapshot == null || snapshot.data == null) {
            return List.of();
        }
        return new ArrayList<>(snapshot.data.keySet());
    }

    public Optional<Integer> getCountForSensor(String sensorId) {
        TrafficSnapshot snapshot = getSnapshot();
        if (snapshot == null || snapshot.data == null) {
            return Optional.empty();
        }
        SensorData sensorData = snapshot.data.get(sensorId);
        if (sensorData == null) {
            return Optional.empty();
        }
        int count = getCountForSensorData(sensorData);
        return Optional.of(count);
    }

    private int getCountForSensorData(SensorData sensorData) {
        try {
            if (sensorData.results == null || sensorData.results.timeWindows == null) {
                return 0;
            }
            var tw = sensorData.results.timeWindows.get(TIME_WINDOW);
            if (tw == null || tw.t1 == null || tw.t1.count == null) {
                return 0;
            }
            return tw.t1.count;
        } catch (Exception e) {
            return 0;
        }
    }
}
